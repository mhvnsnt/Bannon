// Copyright BANNON.
#include "BannonMDickieBases.h"

namespace
{
	FBannonBaseBodyEntry MakeBase(EMBannonBaseBody Body, const TCHAR* Key, const TCHAR* Display, const TCHAR* Arch,
		const TCHAR* MeshPath, const TCHAR* Source, const TCHAR* Fallback)
	{
		FBannonBaseBodyEntry Entry;
		Entry.BaseBody = Body;
		Entry.BaseKey = FName(Key);
		Entry.DisplayName = Display;
		Entry.Archetype = Arch;
		Entry.ExpectedMeshPath = MeshPath;
		Entry.SourceGLB = Source;
		Entry.FallbackGLB = Fallback;
		return Entry;
	}
}

UBannonMDickieBaseLibrary::UBannonMDickieBaseLibrary()
{
	Bases = GetDefaultBases();
}

TArray<FBannonBaseBodyEntry> UBannonMDickieBaseLibrary::GetDefaultBases()
{
	// Source GLBs per docs/MDICKIE_BASES.md (assets/models/mdickie_bases/).
	// Fallbacks per the web build's MDICKIE_BASE_FILES (BANNON_v150.html).
	// Expected UE paths follow the /Game/MDICKIE/Bases/ convention recorded in
	// docs/MDICKIE_STEAM_EXTRACTION.md; the importer confirms the real names.
	TArray<FBannonBaseBodyEntry> Out;
	Out.Add(MakeBase(EMBannonBaseBody::Monster, TEXT("MONSTER"), TEXT("Monster"), TEXT("monster"),
		TEXT("/Game/MDICKIE/Bases/SKM_Monster"), TEXT("assets/models/mdickie_bases/MONSTER.glb"), TEXT("")));
	Out.Add(MakeBase(EMBannonBaseBody::Powerhouse, TEXT("POWERHOUSE"), TEXT("Powerhouse"), TEXT("powerhouse"),
		TEXT("/Game/MDICKIE/Bases/SKM_Powerhouse"), TEXT("assets/models/mdickie_bases/POWERHOUSE.glb"),
		TEXT("assets/models/TITAN_v2.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Technician, TEXT("TECHNICIAN"), TEXT("Technician"), TEXT("technician"),
		TEXT("/Game/MDICKIE/Bases/SKM_Technician"), TEXT("assets/models/mdickie_bases/TECHNICIAN.glb"),
		TEXT("assets/models/CIPHER_rigged_repaired.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Brawler, TEXT("BRAWLER"), TEXT("Brawler"), TEXT("brawler"),
		TEXT("/Game/MDICKIE/Bases/SKM_Brawler"), TEXT("assets/models/mdickie_bases/BRAWLER.glb"),
		TEXT("assets/models/BRUTUS_repaired.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Cruiser, TEXT("CRUISER"), TEXT("Cruiser"), TEXT("highFlyer"),
		TEXT("/Game/MDICKIE/Bases/SKM_Cruiser"), TEXT("assets/models/mdickie_bases/CRUISER.glb"),
		TEXT("assets/models/VIPER.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Luchador, TEXT("LUCHADOR"), TEXT("Luchador"), TEXT("luchador"),
		TEXT("/Game/MDICKIE/Bases/SKM_Luchador"), TEXT("assets/models/mdickie_bases/LUCHADOR.glb"),
		TEXT("assets/models/EL_TORO_DE_ORO_repaired.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Suit, TEXT("SUIT"), TEXT("Suit"), TEXT("manager"),
		TEXT("/Game/MDICKIE/Bases/SKM_Suit"), TEXT("assets/models/mdickie_bases/SUIT.glb"),
		TEXT("assets/models/STAN_COMBS_gear_repaired.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Female, TEXT("FEMALE"), TEXT("Female"), TEXT("female"),
		TEXT("/Game/MDICKIE/Bases/SKM_Female"), TEXT("assets/models/mdickie_bases/FEMALE.glb"),
		TEXT("assets/models/TYNESHIA_repaired.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::FemaleAthletic, TEXT("FEMALE_ATHLETIC"), TEXT("Female Athletic"), TEXT("femaleAthletic"),
		TEXT("/Game/MDICKIE/Bases/SKM_FemaleAthletic"), TEXT("assets/models/mdickie_bases/FEMALE_ATHLETIC.glb"),
		TEXT("assets/models/ONYX_skinned.glb")));
	Out.Add(MakeBase(EMBannonBaseBody::Referee, TEXT("REFEREE"), TEXT("Referee"), TEXT("referee"),
		TEXT("/Game/MDICKIE/Bases/SKM_Referee"), TEXT("assets/models/mdickie_bases/REFEREE.glb"),
		TEXT("assets/models/STAN_COMBS_gear_repaired.glb")));
	return Out;
}

EMBannonBaseBody UBannonMDickieBaseLibrary::ResolveBaseForCharacter(FName CharacterID, FName Archetype, bool bIsFemale) const
{
	// Named overrides — the web build's MDICKIE_MAP (BANNON_v150.html), same keys.
	static const TMap<FName, EMBannonBaseBody> NamedOverrides = {
		{ FName(TEXT("VAIN_ABEL")), EMBannonBaseBody::Monster },
		{ FName(TEXT("IRON_TUSK")), EMBannonBaseBody::Monster },
		{ FName(TEXT("GRAVE")), EMBannonBaseBody::Monster },
		{ FName(TEXT("MOKK_GNARLY")), EMBannonBaseBody::Monster },
		{ FName(TEXT("KRUSHA_P")), EMBannonBaseBody::Monster },
		{ FName(TEXT("TITAN")), EMBannonBaseBody::Monster },
		{ FName(TEXT("GOLEM")), EMBannonBaseBody::Monster },
		{ FName(TEXT("THE_BOULDER")), EMBannonBaseBody::Powerhouse },
		{ FName(TEXT("EL_TORO_DE_ORO")), EMBannonBaseBody::Powerhouse },
		{ FName(TEXT("BRUTUS")), EMBannonBaseBody::Powerhouse },
		{ FName(TEXT("LOCOMOTIVE")), EMBannonBaseBody::Powerhouse },
		{ FName(TEXT("TRIPLE_XXX")), EMBannonBaseBody::Powerhouse },
		{ FName(TEXT("KRAY_Z")), EMBannonBaseBody::Brawler },
		{ FName(TEXT("JUDAS_MESSIAH")), EMBannonBaseBody::Technician },
		{ FName(TEXT("THE_SAINT")), EMBannonBaseBody::Technician },
		{ FName(TEXT("DRAKE_VANE")), EMBannonBaseBody::Technician },
		{ FName(TEXT("JOHN_FORD")), EMBannonBaseBody::Technician },
		{ FName(TEXT("THE_THINKER")), EMBannonBaseBody::Technician },
		{ FName(TEXT("THE_REPETITION")), EMBannonBaseBody::Technician },
		{ FName(TEXT("KID_GLIDE")), EMBannonBaseBody::Cruiser },
		{ FName(TEXT("AIR_JORDAN")), EMBannonBaseBody::Cruiser },
		{ FName(TEXT("THE_VELOCITY")), EMBannonBaseBody::Cruiser },
		{ FName(TEXT("LUNA_GNARLY")), EMBannonBaseBody::FemaleAthletic },
		{ FName(TEXT("ASTRID")), EMBannonBaseBody::FemaleAthletic },
		{ FName(TEXT("TIGHTROPE")), EMBannonBaseBody::FemaleAthletic },
		{ FName(TEXT("LUCHADOR_RELAMPAGO")), EMBannonBaseBody::Luchador },
		{ FName(TEXT("LUCHADOR_TRUENO")), EMBannonBaseBody::Luchador },
		{ FName(TEXT("REY_FUEGO")), EMBannonBaseBody::Luchador },
		{ FName(TEXT("THE_BAD_GAL")), EMBannonBaseBody::Female },
		{ FName(TEXT("MELISSA_KENNEDY")), EMBannonBaseBody::Female },
		{ FName(TEXT("LADY_RHIANNON")), EMBannonBaseBody::Female },
		{ FName(TEXT("QUEEN_TYNESHIA")), EMBannonBaseBody::Female },
		{ FName(TEXT("COMMENTATOR_MARKS")), EMBannonBaseBody::Suit },
		{ FName(TEXT("RING_ANNOUNCER")), EMBannonBaseBody::Suit },
		{ FName(TEXT("COMMENTARY_VOICE_A")), EMBannonBaseBody::Suit },
		{ FName(TEXT("COMMENTARY_VOICE_B")), EMBannonBaseBody::Suit },
		{ FName(TEXT("REFEREE")), EMBannonBaseBody::Referee },
	};
	if (const EMBannonBaseBody* Found = NamedOverrides.Find(CharacterID))
	{
		return *Found;
	}
	// Archetype + gender fallback — the web build's mdickieBaseFor, same rules.
	if (bIsFemale)
	{
		if (Archetype == FName(TEXT("highFlyer")) || Archetype == FName(TEXT("technician")))
		{
			return EMBannonBaseBody::FemaleAthletic;
		}
		return EMBannonBaseBody::Female;
	}
	if (Archetype == FName(TEXT("powerhouse"))) return EMBannonBaseBody::Powerhouse;
	if (Archetype == FName(TEXT("technician")) || Archetype == FName(TEXT("enigma"))) return EMBannonBaseBody::Technician;
	if (Archetype == FName(TEXT("highFlyer"))) return EMBannonBaseBody::Cruiser;
	if (Archetype == FName(TEXT("luchador"))) return EMBannonBaseBody::Luchador;
	return EMBannonBaseBody::Brawler;
}

bool UBannonMDickieBaseLibrary::FindBaseEntry(EMBannonBaseBody BaseBody, FBannonBaseBodyEntry& OutEntry) const
{
	for (const FBannonBaseBodyEntry& Entry : Bases)
	{
		if (Entry.BaseBody == BaseBody)
		{
			OutEntry = Entry;
			return true;
		}
	}
	return false;
}

bool UBannonMDickieBaseLibrary::IsBaseMeshAvailable(EMBannonBaseBody BaseBody) const
{
	FBannonBaseBodyEntry Entry;
	if (!FindBaseEntry(BaseBody, Entry)) return false;
	if (Entry.PartAsset.IsNull()) return false;
	const UCreationPartAsset* Part = Entry.PartAsset.Get();
	if (!Part) return false;
	return !Part->PartMesh.IsNull() && Part->PartMesh.Get() != nullptr;
}

USkeletalMesh* UBannonMDickieBaseLibrary::LoadBaseMesh(EMBannonBaseBody BaseBody) const
{
	FBannonBaseBodyEntry Entry;
	if (!FindBaseEntry(BaseBody, Entry)) return nullptr;
	if (Entry.PartAsset.IsNull())
	{
		UE_LOG(LogTemp, Log, TEXT("MDickie base %s: no part asset yet (Steam meshes gated)"), *Entry.BaseKey.ToString());
		return nullptr;
	}
	UCreationPartAsset* Part = Entry.PartAsset.LoadSynchronous();
	if (!Part || Part->PartMesh.IsNull())
	{
		return nullptr;
	}
	USkeletalMesh* Mesh = Part->PartMesh.LoadSynchronous();
	if (!Mesh)
	{
		UE_LOG(LogTemp, Log, TEXT("MDickie base %s: mesh not imported yet, falling back"), *Entry.BaseKey.ToString());
	}
	return Mesh;
}
