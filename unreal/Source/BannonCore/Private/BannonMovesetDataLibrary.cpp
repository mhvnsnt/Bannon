// Copyright BANNON.
#include "BannonMovesetDataLibrary.h"

#include "Dom/JsonObject.h"
#include "Dom/JsonValue.h"
#include "Engine/DataTable.h"
#include "Misc/FileHelper.h"
#include "Serialization/JsonReader.h"
#include "Serialization/JsonSerializer.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonMoveset, Log, All);

namespace
{
	// --- small JSON helpers (field present + right type, else a default) ---
	FString JsonString(const TSharedPtr<FJsonObject>& Obj, const TCHAR* Key, const FString& Default = TEXT(""))
	{
		FString Value;
		return Obj->TryGetStringField(Key, Value) ? Value : Default;
	}

	int32 JsonInt(const TSharedPtr<FJsonObject>& Obj, const TCHAR* Key, int32 Default = 0)
	{
		int32 Value = Default;
		// AKI damage numbers arrive as JSON numbers; GetIntegerField handles them.
		return Obj->TryGetNumberField(Key, Value) ? Value : Default;
	}

	TArray<FString> JsonStringArray(const TSharedPtr<FJsonObject>& Obj, const TCHAR* Key)
	{
		TArray<FString> Out;
		const TArray<TSharedPtr<FJsonValue>>* Arr = nullptr;
		if (Obj->TryGetArrayField(Key, Arr))
		{
			for (const TSharedPtr<FJsonValue>& V : *Arr)
			{
				FString S;
				if (V->TryGetString(S))
				{
					Out.Add(S);
				}
			}
		}
		return Out;
	}

	// --- AKI mapping (same rules as unreal/Tools/convert_moveset_to_ue.py) ---
	FString AkiPrefix(EBannonMoveSource Source)
	{
		switch (Source)
		{
		case EBannonMoveSource::AkiNoMercy: return TEXT("nm");
		case EBannonMoveSource::AkiVPW2: return TEXT("vpw2");
		case EBannonMoveSource::AkiKingOfColosseum2: return TEXT("koc2");
		default: return TEXT("aki");
		}
	}

	int32 AkiPower(const FString& MenuLabel, int32 Damage)
	{
		const FString Label = MenuLabel.ToLower();
		int32 Base = 50;
		if (Label.Contains(TEXT("special"))) Base = 82;
		else if (Label.Contains(TEXT("strong"))) Base = 62;
		else if (Label.Contains(TEXT("weak"))) Base = 35;
		return FMath::Clamp(Base + FMath::Clamp(Damage - 10, -10, 10), 5, 95);
	}

	void AkiPosition(const FString& MenuLabel, FName& OutFrom, EBannonOpponentState& OutState,
		EBannonFacing& OutFacing, EBannonLocation& OutLocation,
		FName& OutGroup, FName& OutClass)
	{
		const FString Label = MenuLabel.ToLower();
		const bool bRear = Label.Contains(TEXT("back turnbuckle")) || Label.Contains(TEXT("back grapple"))
			|| Label.Contains(TEXT("rear"));
		OutFacing = bRear ? EBannonFacing::Rear : EBannonFacing::Front;
		if (Label.Contains(TEXT("turnbuckle")) || Label.Contains(TEXT("corner")))
		{
			OutFrom = TEXT("CORNER"); OutState = EBannonOpponentState::StunnedInCorner;
			OutLocation = EBannonLocation::Corner; OutGroup = TEXT("Corner"); OutClass = TEXT("Standing Corner");
		}
		else if (Label.Contains(TEXT("apron")) || Label.Contains(TEXT("ringside")))
		{
			OutFrom = TEXT("APRON"); OutState = EBannonOpponentState::OnApron;
			OutLocation = EBannonLocation::Apron; OutGroup = TEXT("Apron");
			OutClass = Label.Contains(TEXT("dive")) ? TEXT("Dive to Outside") : TEXT("Grapples Front");
		}
		else if (Label.Contains(TEXT("running")) || Label.Contains(TEXT("irish whip")))
		{
			OutFrom = TEXT("RUNNING"); OutState = EBannonOpponentState::Standing;
			OutLocation = EBannonLocation::NearRopes; OutGroup = TEXT("Running"); OutClass = TEXT("Running Strikes");
		}
		else if (Label.Contains(TEXT("ground")) || Label.Contains(TEXT("downed"))
			|| Label.Contains(TEXT("lying")) || Label.Contains(TEXT("recovering")))
		{
			OutFrom = TEXT("GROUNDED"); OutState = EBannonOpponentState::GroundedFaceUp;
			OutFacing = EBannonFacing::Front; OutLocation = EBannonLocation::CenterRing;
			OutGroup = TEXT("Ground"); OutClass = TEXT("Face Up");
		}
		else if (Label.Contains(TEXT("top rope")) || Label.Contains(TEXT("diving")) || Label.Contains(TEXT("flying")))
		{
			OutFrom = TEXT("TOP_ROPE"); OutState = EBannonOpponentState::OnTopRope;
			OutLocation = EBannonLocation::TopRope; OutGroup = TEXT("Top Rope"); OutClass = TEXT("Top Rope");
		}
		else if (bRear)
		{
			OutFrom = TEXT("STANDING_REAR"); OutState = EBannonOpponentState::Standing;
			OutLocation = EBannonLocation::CenterRing; OutGroup = TEXT("Standing"); OutClass = TEXT("Grapples Rear");
		}
		else
		{
			OutFrom = TEXT("STANDING_FRONT"); OutState = EBannonOpponentState::Standing;
			OutLocation = EBannonLocation::CenterRing; OutGroup = TEXT("Standing"); OutClass = TEXT("Grapples Front");
		}
	}

	EBannonEngineKind AkiEngineKind(const FString& MenuLabel, const FString& Name)
	{
		const FString Label = (MenuLabel + TEXT(" ") + Name).ToLower();
		auto HasAny = [&Label](std::initializer_list<const TCHAR*> Words)
		{
			for (const TCHAR* W : Words)
			{
				if (Label.Contains(W)) return true;
			}
			return false;
		};
		if (HasAny({TEXT("submission"), TEXT("hold"), TEXT("lock"), TEXT("stretch"), TEXT("crab"), TEXT("clutch")})) return EBannonEngineKind::Sub;
		if (Label.Contains(TEXT("pin")) || Label.Contains(TEXT("roll up")) || Label.Contains(TEXT("rollup"))) return EBannonEngineKind::Pin;
		if (HasAny({TEXT("dive"), TEXT("flying"), TEXT("splash"), TEXT("moonsault"), TEXT("plancha"), TEXT("senton")})) return EBannonEngineKind::Dive;
		if (HasAny({TEXT("strike"), TEXT("striking"), TEXT("kick"), TEXT("punch"), TEXT("chop"), TEXT("stomp"),
			TEXT("elbow"), TEXT("knee"), TEXT("slap"), TEXT("dropkick"), TEXT("recovering")})) return EBannonEngineKind::Strike;
		if (Label.Contains(TEXT("taunt"))) return EBannonEngineKind::Taunt;
		if (HasAny({TEXT("stance"), TEXT("walking"), TEXT("waist")})) return EBannonEngineKind::Position;
		return EBannonEngineKind::Pos;
	}

	EBannonComboEnderType EnderFromString(const FString& S)
	{
		if (S == TEXT("stun_strike")) return EBannonComboEnderType::StunStrike;
		if (S == TEXT("ko_strike")) return EBannonComboEnderType::KOStrike;
		if (S == TEXT("technical_takedown")) return EBannonComboEnderType::TechnicalTakedown;
		if (S == TEXT("light_grapple")) return EBannonComboEnderType::LightGrapple;
		if (S == TEXT("heavy_grapple")) return EBannonComboEnderType::HeavyGrapple;
		if (S == TEXT("submission")) return EBannonComboEnderType::Submission;
		return EBannonComboEnderType::KnockdownStrike;
	}

	EBannonAIPriority PriorityFromString(const FString& S)
	{
		if (S == TEXT("preferred")) return EBannonAIPriority::Preferred;
		if (S == TEXT("rare")) return EBannonAIPriority::Rare;
		return EBannonAIPriority::Normal;
	}

	EBannonAIRepetition RepetitionFromString(const FString& S)
	{
		if (S == TEXT("often")) return EBannonAIRepetition::Often;
		if (S == TEXT("rarely")) return EBannonAIRepetition::Rarely;
		return EBannonAIRepetition::Normal;
	}

	EBannonAITiming TimingFromString(const FString& S)
	{
		if (S == TEXT("early")) return EBannonAITiming::Early;
		if (S == TEXT("late")) return EBannonAITiming::Late;
		return EBannonAITiming::Anytime;
	}
}

TArray<FBannonMoveRow> UBannonMovesetDataLibrary::LoadMoveTable(const UDataTable* Table)
{
	TArray<FBannonMoveRow> Out;
	if (!Table || Table->GetRowStruct() != FBannonMoveRow::StaticStruct())
	{
		if (Table)
		{
			UE_LOG(LogBannonMoveset, Warning, TEXT("LoadMoveTable: table %s is not a FBannonMoveRow table."),
				*Table->GetName());
		}
		return Out;
	}
	for (const auto& Pair : Table->GetRowMap())
	{
		Out.Add(*reinterpret_cast<const FBannonMoveRow*>(Pair.Value));
	}
	return Out;
}

TArray<FBannonMovesetSlotDef> UBannonMovesetDataLibrary::LoadSlotTable(const UDataTable* Table)
{
	TArray<FBannonMovesetSlotDef> Out;
	if (!Table || Table->GetRowStruct() != FBannonMovesetSlotDef::StaticStruct())
	{
		if (Table)
		{
			UE_LOG(LogBannonMoveset, Warning, TEXT("LoadSlotTable: table %s is not a FBannonMovesetSlotDef table."),
				*Table->GetName());
		}
		return Out;
	}
	for (const auto& Pair : Table->GetRowMap())
	{
		Out.Add(*reinterpret_cast<const FBannonMovesetSlotDef*>(Pair.Value));
	}
	return Out;
}

TArray<FBannonPaybackRow> UBannonMovesetDataLibrary::LoadPaybackTable(const UDataTable* Table)
{
	TArray<FBannonPaybackRow> Out;
	if (!Table || Table->GetRowStruct() != FBannonPaybackRow::StaticStruct())
	{
		if (Table)
		{
			UE_LOG(LogBannonMoveset, Warning, TEXT("LoadPaybackTable: table %s is not a FBannonPaybackRow table."),
				*Table->GetName());
		}
		return Out;
	}
	for (const auto& Pair : Table->GetRowMap())
	{
		Out.Add(*reinterpret_cast<const FBannonPaybackRow*>(Pair.Value));
	}
	return Out;
}

TArray<FBannonMoveAnimRow> UBannonMovesetDataLibrary::LoadMoveAnimTable(const UDataTable* Table)
{
	TArray<FBannonMoveAnimRow> Out;
	if (!Table || Table->GetRowStruct() != FBannonMoveAnimRow::StaticStruct())
	{
		if (Table)
		{
			UE_LOG(LogBannonMoveset, Warning, TEXT("LoadMoveAnimTable: table %s is not a FBannonMoveAnimRow table."),
				*Table->GetName());
		}
		return Out;
	}
	for (const auto& Pair : Table->GetRowMap())
	{
		Out.Add(*reinterpret_cast<const FBannonMoveAnimRow*>(Pair.Value));
	}
	return Out;
}

TArray<FBannonMoveAnimRow> UBannonMovesetDataLibrary::FindAnimsForMove(
	const TArray<FBannonMoveAnimRow>& AnimMap, FName MoveID)
{
	TArray<FBannonMoveAnimRow> Out;
	for (const FBannonMoveAnimRow& Row : AnimMap)
	{
		if (Row.MoveId == MoveID)
		{
			Out.Add(Row);
		}
	}
	Out.Sort([](const FBannonMoveAnimRow& A, const FBannonMoveAnimRow& B)
	{
		return A.AnimId < B.AnimId;
	});
	return Out;
}

void UBannonMovesetDataLibrary::GetAnimPairForMove(const TArray<FBannonMoveAnimRow>& AnimMap,
	FName MoveID, FBannonMoveAnimRow& OutAttacker, bool& bHasAttacker,
	FBannonMoveAnimRow& OutVictim, bool& bHasVictim)
{
	bHasAttacker = false;
	bHasVictim = false;
	OutAttacker = FBannonMoveAnimRow();
	OutVictim = FBannonMoveAnimRow();

	// Prefer HIGH-confidence rows; a MEDIUM pair beats a HIGH single with
	// no partner only when the single has no partner at all (handled by
	// the two passes: first pass takes HIGH pairs, second pass fills gaps
	// with the best remaining row of each side).
	const TArray<FBannonMoveAnimRow> Rows = FindAnimsForMove(AnimMap, MoveID);
	for (int32 Pass = 0; Pass < 2; ++Pass)
	{
		for (const FBannonMoveAnimRow& Row : Rows)
		{
			const bool bHigh = Row.Confidence == EBannonAnimConfidence::High;
			if (Pass == 0 && !bHigh)
			{
				continue;
			}
			if (Row.Side == EBannonAnimSide::Attacker && !bHasAttacker)
			{
				OutAttacker = Row;
				bHasAttacker = true;
			}
			else if (Row.Side == EBannonAnimSide::Victim && !bHasVictim)
			{
				OutVictim = Row;
				bHasVictim = true;
			}
		}
	}
}

TArray<FBannonMoveRow> UBannonMovesetDataLibrary::MergeMoveTables(const TArray<FBannonMoveRow>& First,
	const TArray<FBannonMoveRow>& Second)
{
	TArray<FBannonMoveRow> Merged = First;
	TSet<FName> Seen;
	for (const FBannonMoveRow& Row : First)
	{
		Seen.Add(Row.MoveID);
	}
	for (const FBannonMoveRow& Row : Second)
	{
		if (Seen.Contains(Row.MoveID))
		{
			UE_LOG(LogBannonMoveset, Warning, TEXT("MergeMoveTables: duplicate MoveID %s dropped (first table wins)."),
				*Row.MoveID.ToString());
			continue;
		}
		Seen.Add(Row.MoveID);
		Merged.Add(Row);
	}
	return Merged;
}

bool UBannonMovesetDataLibrary::FindMove(const TArray<FBannonMoveRow>& Moves, FName MoveID, FBannonMoveRow& OutMove)
{
	for (const FBannonMoveRow& Row : Moves)
	{
		if (Row.MoveID == MoveID)
		{
			OutMove = Row;
			return true;
		}
	}
	return false;
}

bool UBannonMovesetDataLibrary::MoveFitsSlot(const FBannonMoveRow& Move, const FBannonMovesetSlotDef& Slot)
{
	// Every check is "must match" — same rules as the web editor's SlotFilter.
	if (Slot.AllowedFrom.Num() > 0 && !Slot.AllowedFrom.Contains(Move.FromPosition))
	{
		return false;
	}
	if (Slot.AllowedKinds.Num() > 0 && !Slot.AllowedKinds.Contains(Move.EngineKind))
	{
		return false;
	}
	if (Slot.MaxPower >= 0 && Move.Power >= 0 && Move.Power > Slot.MaxPower)
	{
		return false;
	}
	if (Slot.MinPower >= 0 && (Move.Power < 0 || Move.Power < Slot.MinPower))
	{
		return false;
	}
	if (Slot.bDirtyOnly && !Move.bDirty)
	{
		return false;
	}
	if (Slot.bShowmanshipOnly && !Move.bShowmanship)
	{
		return false;
	}
	if (Slot.TauntKind != EBannonTauntKind::None && Move.TauntKind != Slot.TauntKind)
	{
		return false;
	}
	if (!Slot.Limb.IsNone() && Move.Limb != Slot.Limb)
	{
		return false;
	}
	return true;
}

TArray<FBannonMoveRow> UBannonMovesetDataLibrary::GetMovesForSlot(const TArray<FBannonMoveRow>& Moves,
	const FBannonMovesetSlotDef& Slot)
{
	TArray<FBannonMoveRow> Out;
	for (const FBannonMoveRow& Move : Moves)
	{
		if (MoveFitsSlot(Move, Slot))
		{
			Out.Add(Move);
		}
	}
	return Out;
}

TArray<FString> UBannonMovesetDataLibrary::ValidateMoveset(const FBannonMovesetState& State,
	const TArray<FBannonMoveRow>& Moves, const TArray<FBannonMovesetSlotDef>& Slots)
{
	TArray<FString> Issues;
	TSet<FName> ValidMoveIds;
	for (const FBannonMoveRow& Row : Moves)
	{
		ValidMoveIds.Add(Row.MoveID);
	}
	TMap<FName, FString> SlotLabels;
	for (const FBannonMovesetSlotDef& Slot : Slots)
	{
		SlotLabels.Add(Slot.SlotId, Slot.Label);
	}
	auto CheckMove = [&ValidMoveIds, &Issues](FName MoveId, const FString& Where)
	{
		if (MoveId.IsNone())
		{
			return;
		}
		if (!ValidMoveIds.Contains(MoveId))
		{
			Issues.Add(FString::Printf(TEXT("%s points to a move that is not in the catalogue: %s."),
				*Where, *MoveId.ToString()));
		}
	};
	for (const auto& Pair : State.Slots)
	{
		const FString* Label = SlotLabels.Find(Pair.Key);
		if (!Label)
		{
			Issues.Add(FString::Printf(TEXT("Unknown slot in the moveset: %s."), *Pair.Key.ToString()));
			continue;
		}
		CheckMove(Pair.Value, FString::Printf(TEXT("Slot %s"), **Label));
	}
	if (State.Signatures.Num() != BannonMoveset::MaxSignatures)
	{
		Issues.Add(FString::Printf(TEXT("Signatures must have exactly %d slots."), BannonMoveset::MaxSignatures));
	}
	if (State.Finishers.Num() != BannonMoveset::MaxFinishers)
	{
		Issues.Add(FString::Printf(TEXT("Finishers must have exactly %d slots."), BannonMoveset::MaxFinishers));
	}
	for (int32 i = 0; i < State.Signatures.Num(); ++i)
	{
		CheckMove(State.Signatures[i], FString::Printf(TEXT("Signature %d"), i + 1));
	}
	for (int32 i = 0; i < State.Finishers.Num(); ++i)
	{
		CheckMove(State.Finishers[i], FString::Printf(TEXT("Finisher %d"), i + 1));
	}
	CheckMove(State.SuperFinisher, TEXT("Super Finisher"));
	if (State.Paybacks.Num() == 2 && !State.Paybacks[0].IsNone() && State.Paybacks[0] == State.Paybacks[1])
	{
		Issues.Add(TEXT("The same payback is equipped twice — pick two different ones."));
	}
	if (State.Combos.Num() != BannonMoveset::ComboCount)
	{
		Issues.Add(FString::Printf(TEXT("Combos must have exactly %d chains."), BannonMoveset::ComboCount));
	}
	for (const FBannonComboChain& Chain : State.Combos)
	{
		const FString Where = Chain.Name.IsEmpty() ? Chain.Id.ToString() : Chain.Name;
		if (Chain.Steps.Num() == 0 && Chain.EnderMoveId.IsNone())
		{
			continue; // empty chain: fine
		}
		if (Chain.Steps.Num() > 0 && Chain.Steps.Num() < BannonMoveset::ComboMinSteps)
		{
			Issues.Add(FString::Printf(TEXT("%s needs at least %d hits in the chain."), *Where, BannonMoveset::ComboMinSteps));
		}
		if (Chain.Steps.Num() > BannonMoveset::ComboMaxSteps)
		{
			Issues.Add(FString::Printf(TEXT("%s has too many hits — %d at most."), *Where, BannonMoveset::ComboMaxSteps));
		}
		if (Chain.Steps.Num() > 0 && Chain.Steps[0] != EBannonComboStep::Light)
		{
			Issues.Add(FString::Printf(TEXT("%s must start with a light attack."), *Where));
		}
		if (Chain.Steps.Num() > 0 && Chain.EnderMoveId.IsNone())
		{
			Issues.Add(FString::Printf(TEXT("%s has a chain but no ender move picked."), *Where));
		}
		CheckMove(Chain.EnderMoveId, Where + TEXT(" ender"));
	}
	return Issues;
}

bool UBannonMovesetDataLibrary::LoadMovesetFromJson(const FString& JsonText, FBannonMovesetState& OutState,
	FString& OutError)
{
	TSharedPtr<FJsonObject> Root;
	const TSharedRef<TJsonReader<>> Reader = TJsonReaderFactory<>::Create(JsonText);
	if (!FJsonSerializer::Deserialize(Reader, Root) || !Root.IsValid())
	{
		OutError = TEXT("Moveset JSON did not parse.");
		return false;
	}
	if (JsonInt(Root, TEXT("Version"), 0) != 1)
	{
		OutError = TEXT("Moveset JSON is not version 1.");
		return false;
	}
	FBannonMovesetState State;
	const TSharedPtr<FJsonObject>* SlotsObj = nullptr;
	if (Root->TryGetObjectField(TEXT("Slots"), SlotsObj) && SlotsObj && (*SlotsObj).IsValid())
	{
		for (const auto& Pair : (*SlotsObj)->Values)
		{
			FString MoveId;
			if (Pair.Value->TryGetString(MoveId) && !MoveId.IsEmpty())
			{
				State.Slots.Add(FName(*Pair.Key), FName(*MoveId));
			}
		}
	}
	const TArray<TSharedPtr<FJsonValue>>* CombosArr = nullptr;
	if (Root->TryGetArrayField(TEXT("Combos"), CombosArr))
	{
		for (const TSharedPtr<FJsonValue>& V : *CombosArr)
		{
			const TSharedPtr<FJsonObject> C = V->AsObject();
			if (!C.IsValid())
			{
				continue;
			}
			FBannonComboChain Chain;
			Chain.Id = FName(*JsonString(C, TEXT("Id")));
			Chain.Name = JsonString(C, TEXT("Name"));
			for (const FString& S : JsonStringArray(C, TEXT("Steps")))
			{
				Chain.Steps.Add(S == TEXT("heavy") ? EBannonComboStep::Heavy : EBannonComboStep::Light);
			}
			Chain.Ender = EnderFromString(JsonString(C, TEXT("Ender")));
			const FString EnderMove = JsonString(C, TEXT("EnderMoveId"));
			Chain.EnderMoveId = EnderMove.IsEmpty() ? NAME_None : FName(*EnderMove);
			State.Combos.Add(Chain);
		}
	}
	// Pad the combo list to 30 with empty chains (the JSON only stores named ones).
	while (State.Combos.Num() < BannonMoveset::ComboCount)
	{
		FBannonComboChain Chain;
		const int32 N = State.Combos.Num() + 1;
		Chain.Id = FName(*FString::Printf(TEXT("combo_%02d"), N));
		Chain.Name = FString::Printf(TEXT("Combo %d"), N);
		State.Combos.Add(Chain);
	}
	for (const FString& S : JsonStringArray(Root, TEXT("Signatures")))
	{
		State.Signatures.Add(S.IsEmpty() ? NAME_None : FName(*S));
	}
	for (const FString& S : JsonStringArray(Root, TEXT("Finishers")))
	{
		State.Finishers.Add(S.IsEmpty() ? NAME_None : FName(*S));
	}
	const FString Super = JsonString(Root, TEXT("SuperFinisher"));
	State.SuperFinisher = Super.IsEmpty() ? NAME_None : FName(*Super);
	const TArray<TSharedPtr<FJsonValue>>* PayArr = nullptr;
	if (Root->TryGetArrayField(TEXT("Paybacks"), PayArr))
	{
		for (const TSharedPtr<FJsonValue>& V : *PayArr)
		{
			FString S;
			State.Paybacks.Add(V->TryGetString(S) && !S.IsEmpty() ? FName(*S) : NAME_None);
		}
	}
	State.PrimaryPayback = JsonInt(Root, TEXT("PrimaryPayback"), 0) == 1 ? 1 : 0;
	const TSharedPtr<FJsonObject>* AiObj = nullptr;
	if (Root->TryGetObjectField(TEXT("AISettings"), AiObj) && AiObj && (*AiObj).IsValid())
	{
		for (const auto& Pair : (*AiObj)->Values)
		{
			const TSharedPtr<FJsonObject> A = Pair.Value->AsObject();
			if (!A.IsValid())
			{
				continue;
			}
			FBannonAISettings Settings;
			Settings.Priority = PriorityFromString(JsonString(A, TEXT("priority"), TEXT("normal")));
			Settings.Repetition = RepetitionFromString(JsonString(A, TEXT("repetition"), TEXT("normal")));
			Settings.Timing = TimingFromString(JsonString(A, TEXT("timing"), TEXT("anytime")));
			State.AISettings.Add(FName(*Pair.Key), Settings);
		}
	}
	OutState = State;
	OutError.Reset();
	return true;
}

bool UBannonMovesetDataLibrary::LoadMovesetFromFile(const FString& FilePath, FBannonMovesetState& OutState,
	FString& OutError)
{
	FString JsonText;
	if (!FFileHelper::LoadFileToString(JsonText, *FilePath))
	{
		OutError = FString::Printf(TEXT("Could not read moveset file: %s"), *FilePath);
		return false;
	}
	return LoadMovesetFromJson(JsonText, OutState, OutError);
}

bool UBannonMovesetDataLibrary::ImportAkiMovesFromJson(const FString& JsonText, EBannonMoveSource Source,
	TArray<FBannonMoveRow>& OutMoves, int32& OutSkipped, FString& OutError)
{
	TArray<TSharedPtr<FJsonValue>> Entries;
	const TSharedRef<TJsonReader<>> Reader = TJsonReaderFactory<>::Create(JsonText);
	if (!FJsonSerializer::Deserialize(Reader, Entries))
	{
		OutError = TEXT("AKI moves JSON did not parse (expected a JSON array of enriched move entries).");
		return false;
	}
	const FString Prefix = AkiPrefix(Source);
	TMap<FString, int32> ByIdentity; // master id (or slug) -> row index, for menu-label merging
	TSet<FName> UsedIds;
	OutMoves.Reset();
	OutSkipped = 0;
	for (const TSharedPtr<FJsonValue>& V : Entries)
	{
		const TSharedPtr<FJsonObject> E = V->AsObject();
		if (!E.IsValid())
		{
			continue;
		}
		const FString Name = JsonString(E, TEXT("name")).TrimStartAndEnd();
		const int32 Master = JsonInt(E, TEXT("master_move_id"), -1);
		if ((Name.IsEmpty() || Name == TEXT("None")) && Master == -1)
		{
			++OutSkipped; // empty menu slot, not a move
			continue;
		}
		const FString Identity = Master != -1
			? FString::Printf(TEXT("m%d"), Master)
			: SlugifyMoveName(Name).ToString();
		const FString MenuLabel = JsonString(E, TEXT("menu_label"));
		if (const int32* Existing = ByIdentity.Find(Identity))
		{
			// Same move in another menu: keep the extra label, don't add a row.
			FBannonMoveRow& Prev = OutMoves[*Existing];
			if (!MenuLabel.IsEmpty() && !Prev.AkiMenuLabel.Contains(MenuLabel))
			{
				Prev.AkiMenuLabel += FString::Printf(TEXT("; %s"), *MenuLabel);
			}
			continue;
		}
		FBannonMoveRow Row;
		Row.SourceGame = Source;
		Row.SourceMoveId = Master != -1 ? FString::Printf(TEXT("%d"), Master) : FString();
		Row.DisplayName = Name;
		FName MoveId = FName(*FString::Printf(TEXT("%s_%s"), *Prefix, *SlugifyMoveName(Name).ToString()));
		if (UsedIds.Contains(MoveId))
		{
			MoveId = FName(*FString::Printf(TEXT("%s_m%d"), *MoveId.ToString(), Master));
		}
		UsedIds.Add(MoveId);
		Row.MoveID = MoveId;
		Row.AkiMenuLabel = MenuLabel;

		const TSharedPtr<FJsonObject>* DmgObj = nullptr;
		const TSharedPtr<FJsonObject> Dmg = E->TryGetObjectField(TEXT("damage"), DmgObj) && DmgObj ? *DmgObj : nullptr;
		const int32 RawDamage = Dmg.IsValid() ? JsonInt(Dmg, TEXT("damage"), 0) : 0;
		Row.Power = AkiPower(MenuLabel, RawDamage);
		Row.StaminaCost = (float)FMath::Clamp(FMath::RoundToInt(Row.Power / 3.0f), 2, 45);
		AkiPosition(MenuLabel, Row.FromPosition, Row.RequiredOpponentState, Row.RequiredFacing,
			Row.RequiredLocation, Row.PositionGroup, Row.MoveClass);
		Row.EngineKind = AkiEngineKind(MenuLabel, Name);
		Row.AnimId = JsonInt(E, TEXT("anim_id"), -1);
		Row.AnimFileId = JsonString(E, TEXT("anim_file_id"));
		Row.DamageIndex = JsonInt(E, TEXT("damage_index"), -1);
		if (Dmg.IsValid())
		{
			Row.SpiritGain = JsonInt(Dmg, TEXT("spirit_gain"), 0);
			Row.SpiritDrain = JsonInt(Dmg, TEXT("spirit_drain"), 0);
			Row.BloodChance = JsonInt(Dmg, TEXT("blood_chance"), 0);
			Row.KOChance = JsonInt(Dmg, TEXT("ko_chance"), 0);
			Row.HeadDamage = JsonInt(Dmg, TEXT("head_damage"), 0);
			Row.BodyDamage = JsonInt(Dmg, TEXT("body_damage"), 0);
			Row.ArmDamage = JsonInt(Dmg, TEXT("arm_damage"), 0);
			Row.LegDamage = JsonInt(Dmg, TEXT("leg_damage"), 0);
			Row.MoveType = JsonInt(Dmg, TEXT("move_type"), -1);
		}
		ByIdentity.Add(Identity, OutMoves.Num());
		OutMoves.Add(Row);
	}
	OutError.Reset();
	return true;
}

FName UBannonMovesetDataLibrary::SlugifyMoveName(const FString& Name)
{
	FString Lower = Name.ToLower();
	FString Out;
	Out.Reserve(Lower.Len());
	bool bLastWasUnderscore = true; // trims leading underscores
	for (const TCHAR C : Lower)
	{
		const bool bAlnum = (C >= TEXT('a') && C <= TEXT('z')) || (C >= TEXT('0') && C <= TEXT('9'));
		if (bAlnum)
		{
			Out.AppendChar(C);
			bLastWasUnderscore = false;
		}
		else if (!bLastWasUnderscore)
		{
			Out.AppendChar(TEXT('_'));
			bLastWasUnderscore = true;
		}
	}
	// Trim a trailing underscore (matches the web regex's ^_+|_+$ strip).
	while (Out.Len() > 0 && Out[Out.Len() - 1] == TEXT('_'))
	{
		Out.LeftChopInline(1);
	}
	return FName(*Out);
}

FBannonMovesetState UBannonMovesetDataLibrary::CreateDefaultMoveset()
{
	FBannonMovesetState State;
	// Slot assignments (98 filled slots — generated from DefaultMoveset_2K.json,
	// which was parsed out of createDefaultMoveset in src/data/moveset2k.ts).
	State.Slots.Add(FName(TEXT("apron_drag")), FName(TEXT("apron_drag_out")));
	State.Slots.Add(FName(TEXT("apron_grapple_in")), FName(TEXT("skyfall_suplex")));
	State.Slots.Add(FName(TEXT("apron_strike_in")), FName(TEXT("roaring_elbow")));
	State.Slots.Add(FName(TEXT("apron_strike_out")), FName(TEXT("superkick_verdict")));
	State.Slots.Add(FName(TEXT("apron_suplex_out")), FName(TEXT("skyfall_suplex")));
	State.Slots.Add(FName(TEXT("carry_cradle")), FName(TEXT("shoulder_reckoning")));
	State.Slots.Add(FName(TEXT("carry_firemans")), FName(TEXT("shoulder_reckoning")));
	State.Slots.Add(FName(TEXT("carry_powerbomb")), FName(TEXT("broken_architect_bomb")));
	State.Slots.Add(FName(TEXT("carry_shoulder")), FName(TEXT("indefinite_suspension")));
	State.Slots.Add(FName(TEXT("carry_slam")), FName(TEXT("lateral_collapse")));
	State.Slots.Add(FName(TEXT("carry_throw")), FName(TEXT("comet_fallaway")));
	State.Slots.Add(FName(TEXT("corner_avalanche_front")), FName(TEXT("avalanche_verdict")));
	State.Slots.Add(FName(TEXT("corner_avalanche_rear")), FName(TEXT("rear_avalanche")));
	State.Slots.Add(FName(TEXT("corner_choke")), FName(TEXT("turnbuckle_choke")));
	State.Slots.Add(FName(TEXT("corner_grapple_heavy")), FName(TEXT("buckle_verdict")));
	State.Slots.Add(FName(TEXT("corner_grapple_light")), FName(TEXT("corner_monkey_flip")));
	State.Slots.Add(FName(TEXT("corner_running")), FName(TEXT("mudhole_liturgy")));
	State.Slots.Add(FName(TEXT("corner_strike")), FName(TEXT("knife_edge_sermon")));
	State.Slots.Add(FName(TEXT("corner_tree_of_woe")), FName(TEXT("mudhole_liturgy")));
	State.Slots.Add(FName(TEXT("dive_barricade")), FName(TEXT("barricade_moonsault")));
	State.Slots.Add(FName(TEXT("dive_middle_rope")), FName(TEXT("meteor_stomp")));
	State.Slots.Add(FName(TEXT("dive_outside")), FName(TEXT("suicide_comet")));
	State.Slots.Add(FName(TEXT("dive_top_grounded")), FName(TEXT("gravity_s_debt")));
	State.Slots.Add(FName(TEXT("dive_top_standing")), FName(TEXT("broken_halo")));
	State.Slots.Add(FName(TEXT("foot_catch")), FName(TEXT("hip_toss_reversal")));
	State.Slots.Add(FName(TEXT("grapple_back_heavy")), FName(TEXT("deadlift_german")));
	State.Slots.Add(FName(TEXT("grapple_back_light")), FName(TEXT("rear_skyfall")));
	State.Slots.Add(FName(TEXT("grapple_front_heavy")), FName(TEXT("broken_architect_bomb")));
	State.Slots.Add(FName(TEXT("grapple_front_light")), FName(TEXT("skyfall_suplex")));
	State.Slots.Add(FName(TEXT("ground_down_deadlift")), FName(TEXT("deadlift_powerbomb")));
	State.Slots.Add(FName(TEXT("ground_down_grapple_heavy")), FName(TEXT("deadlift_chokeslam")));
	State.Slots.Add(FName(TEXT("ground_down_grapple_light")), FName(TEXT("kidney_breaker")));
	State.Slots.Add(FName(TEXT("ground_down_strike")), FName(TEXT("kidney_stomp")));
	State.Slots.Add(FName(TEXT("ground_down_submission")), FName(TEXT("boston_crab")));
	State.Slots.Add(FName(TEXT("ground_seated_grapple")), FName(TEXT("hip_toss_reversal")));
	State.Slots.Add(FName(TEXT("ground_seated_strike")), FName(TEXT("elbow_of_judgment")));
	State.Slots.Add(FName(TEXT("ground_up_deadlift")), FName(TEXT("deadlift_chokeslam")));
	State.Slots.Add(FName(TEXT("ground_up_grapple_heavy")), FName(TEXT("deadlift_powerbomb")));
	State.Slots.Add(FName(TEXT("ground_up_grapple_light")), FName(TEXT("kidney_breaker")));
	State.Slots.Add(FName(TEXT("ground_up_strike")), FName(TEXT("mounted_hammer")));
	State.Slots.Add(FName(TEXT("ground_up_submission")), FName(TEXT("ring_of_saturn")));
	State.Slots.Add(FName(TEXT("hold_ground_sub_1")), FName(TEXT("ring_of_saturn")));
	State.Slots.Add(FName(TEXT("hold_ground_sub_2")), FName(TEXT("fault_line")));
	State.Slots.Add(FName(TEXT("hold_limb_arm")), FName(TEXT("kimura_clause")));
	State.Slots.Add(FName(TEXT("hold_limb_leg")), FName(TEXT("tap_protocol")));
	State.Slots.Add(FName(TEXT("hold_stand_sub_1")), FName(TEXT("silent_sleeper")));
	State.Slots.Add(FName(TEXT("hold_stand_sub_2")), FName(TEXT("standing_armbar")));
	State.Slots.Add(FName(TEXT("hold_working_1")), FName(TEXT("the_structural_collapse")));
	State.Slots.Add(FName(TEXT("hold_working_2")), FName(TEXT("camel_clutch_hold")));
	State.Slots.Add(FName(TEXT("leverage_pin_1")), FName(TEXT("small_package")));
	State.Slots.Add(FName(TEXT("leverage_pin_2")), FName(TEXT("victory_roll")));
	State.Slots.Add(FName(TEXT("leverage_pin_3")), FName(TEXT("schoolboy_roll_up")));
	State.Slots.Add(FName(TEXT("match_cage")), FName(TEXT("broken_halo")));
	State.Slots.Add(FName(TEXT("match_ladder")), FName(TEXT("leap_of_faith")));
	State.Slots.Add(FName(TEXT("match_rumble")), FName(TEXT("comet_fallaway")));
	State.Slots.Add(FName(TEXT("match_table")), FName(TEXT("broken_architect_bomb")));
	State.Slots.Add(FName(TEXT("match_weapons")), FName(TEXT("running_powerslam")));
	State.Slots.Add(FName(TEXT("other_comeback")), FName(TEXT("roaring_elbow")));
	State.Slots.Add(FName(TEXT("other_dirty_1")), FName(TEXT("low_blow")));
	State.Slots.Add(FName(TEXT("other_dirty_2")), FName(TEXT("eye_rake")));
	State.Slots.Add(FName(TEXT("other_drag_attack")), FName(TEXT("kidney_stomp")));
	State.Slots.Add(FName(TEXT("other_run_grapple")), FName(TEXT("running_powerslam")));
	State.Slots.Add(FName(TEXT("other_run_strike")), FName(TEXT("scorpio_lariat")));
	State.Slots.Add(FName(TEXT("other_show_1")), FName(TEXT("showboat_slap")));
	State.Slots.Add(FName(TEXT("other_show_2")), FName(TEXT("backspin_spike")));
	State.Slots.Add(FName(TEXT("pre_attack")), FName(TEXT("stiff_palm")));
	State.Slots.Add(FName(TEXT("pre_pose")), FName(TEXT("signature_pose")));
	State.Slots.Add(FName(TEXT("pre_taunt")), FName(TEXT("crowd_roar")));
	State.Slots.Add(FName(TEXT("rear_strike")), FName(TEXT("stiff_palm")));
	State.Slots.Add(FName(TEXT("rope_lean_grapple")), FName(TEXT("tornado_snap")));
	State.Slots.Add(FName(TEXT("rope_lean_strike")), FName(TEXT("scorpio_lariat")));
	State.Slots.Add(FName(TEXT("rope_rebound_grapple")), FName(TEXT("running_powerslam")));
	State.Slots.Add(FName(TEXT("rope_rebound_strike")), FName(TEXT("big_boot_toll")));
	State.Slots.Add(FName(TEXT("rope_slingshot")), FName(TEXT("slingshot_comet")));
	State.Slots.Add(FName(TEXT("run_grapple")), FName(TEXT("running_powerslam")));
	State.Slots.Add(FName(TEXT("run_strike")), FName(TEXT("scorpio_lariat")));
	State.Slots.Add(FName(TEXT("spring_corner")), FName(TEXT("springboard_moonsault")));
	State.Slots.Add(FName(TEXT("spring_outside")), FName(TEXT("slingshot_comet")));
	State.Slots.Add(FName(TEXT("spring_running")), FName(TEXT("springboard_crossbody")));
	State.Slots.Add(FName(TEXT("spring_standing")), FName(TEXT("corkscrew_comet")));
	State.Slots.Add(FName(TEXT("stand_heavy_down")), FName(TEXT("spinning_back_fist")));
	State.Slots.Add(FName(TEXT("stand_heavy_left")), FName(TEXT("roundhouse_kick")));
	State.Slots.Add(FName(TEXT("stand_heavy_neutral")), FName(TEXT("roaring_elbow")));
	State.Slots.Add(FName(TEXT("stand_heavy_right")), FName(TEXT("roaring_elbow")));
	State.Slots.Add(FName(TEXT("stand_heavy_up")), FName(TEXT("superkick_verdict")));
	State.Slots.Add(FName(TEXT("stand_light_down")), FName(TEXT("forearm_smash")));
	State.Slots.Add(FName(TEXT("stand_light_left")), FName(TEXT("stiff_palm")));
	State.Slots.Add(FName(TEXT("stand_light_neutral")), FName(TEXT("jab_flurry")));
	State.Slots.Add(FName(TEXT("stand_light_right")), FName(TEXT("jab_flurry")));
	State.Slots.Add(FName(TEXT("stand_light_up")), FName(TEXT("knife_edge_chop")));
	State.Slots.Add(FName(TEXT("taunt_crowd")), FName(TEXT("crowd_roar")));
	State.Slots.Add(FName(TEXT("taunt_favorite")), FName(TEXT("signature_pose")));
	State.Slots.Add(FName(TEXT("taunt_opponent")), FName(TEXT("taunt_the_fallen")));
	State.Slots.Add(FName(TEXT("taunt_wakeup")), FName(TEXT("wake_up_call")));
	State.Slots.Add(FName(TEXT("whip_corner")), FName(TEXT("irish_whip")));
	State.Slots.Add(FName(TEXT("whip_normal")), FName(TEXT("irish_whip")));
	State.Slots.Add(FName(TEXT("whip_rebound_attack")), FName(TEXT("scorpio_lariat")));
	State.Slots.Add(FName(TEXT("whip_strong")), FName(TEXT("strong_irish_whip")));

	// 30 combo chains; the 5 named ones below, the rest empty.
	for (int32 i = 0; i < BannonMoveset::ComboCount; ++i)
	{
		FBannonComboChain Chain;
		Chain.Id = FName(*FString::Printf(TEXT("combo_%02d"), i + 1));
		Chain.Name = FString::Printf(TEXT("Combo %d"), i + 1);
		State.Combos.Add(Chain);
	}
	State.Combos[0].Name = TEXT("Opening Flurry");
	State.Combos[0].Steps = { EBannonComboStep::Light, EBannonComboStep::Light, EBannonComboStep::Heavy };
	State.Combos[0].Ender = EBannonComboEnderType::KnockdownStrike;
	State.Combos[0].EnderMoveId = FName(TEXT("roaring_elbow"));
	State.Combos[1].Name = TEXT("Corner Trap");
	State.Combos[1].Steps = { EBannonComboStep::Light, EBannonComboStep::Heavy };
	State.Combos[1].Ender = EBannonComboEnderType::LightGrapple;
	State.Combos[1].EnderMoveId = FName(TEXT("skyfall_suplex"));
	State.Combos[2].Name = TEXT("Power Run");
	State.Combos[2].Steps = { EBannonComboStep::Light, EBannonComboStep::Heavy, EBannonComboStep::Heavy };
	State.Combos[2].Ender = EBannonComboEnderType::HeavyGrapple;
	State.Combos[2].EnderMoveId = FName(TEXT("broken_architect_bomb"));
	State.Combos[3].Name = TEXT("Technical Chain");
	State.Combos[3].Steps = { EBannonComboStep::Light, EBannonComboStep::Light, EBannonComboStep::Light, EBannonComboStep::Heavy };
	State.Combos[3].Ender = EBannonComboEnderType::Submission;
	State.Combos[3].EnderMoveId = FName(TEXT("ring_of_saturn"));
	State.Combos[4].Name = TEXT("Quick Hands");
	State.Combos[4].Steps = { EBannonComboStep::Light, EBannonComboStep::Heavy, EBannonComboStep::Light };
	State.Combos[4].Ender = EBannonComboEnderType::StunStrike;
	State.Combos[4].EnderMoveId = FName(TEXT("superkick_verdict"));

	State.Signatures = { FName(TEXT("executioner_s_drop")), FName(TEXT("spike_verdict")), FName(TEXT("cranium_driver")), FName(TEXT("broken_halo")), FName(TEXT("ring_of_saturn")) };
	State.Finishers = { FName(TEXT("executioner_s_drop")), FName(TEXT("solar_flare")), FName(TEXT("deadlift_spinebuster")), FName(TEXT("leap_of_faith")), FName(TEXT("ring_of_saturn")) };
	State.SuperFinisher = FName(TEXT("solar_flare"));
	State.Paybacks = { FName(TEXT("resiliency")), NAME_None };
	State.PrimaryPayback = 0;
	return State;
}
