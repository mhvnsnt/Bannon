// Copyright BANNON.
// CPU Logic: the Fire Pro-style situation AI, as editable UE data.
//
// A CPU wrestler decides what to do from per-SITUATION percentage tables, split
// by how hurt the OPPONENT is (small / medium / large damage, critical, fatal),
// plus eleven PERSONALITY traits and PRIORITY CHAINS that sequence one move into
// the next. This UObject holds the tables; the math lives in native/include/
// bannon_cpu_logic.h (engine-agnostic, ctest-verified) and this class calls into
// it wherever the types line up. The weighted pick and the chain lookup run here
// instead, because Bannon move ids are FNames and the native header uses ints —
// the algorithm is the same one (see the native header's pickFromRowLottery /
// followPriorityChain), adapted to the id type, not a second system.
//
// Cross-checked against the Fire Pro decompile (Lane W3, 2026-11-19 — see
// docs/MDICKIE_UE_MAP.md §2): two tier systems (LMH 75%/36%, LHF 60%/18%),
// the 0-99 LotOption lottery, priority chains that need the last move to have
// HIT and scan all 12 links, and the trait formulas (ukemi by tier, rule-break
// chance, breath thresholds, tag-out timing). The percentages in the default
// archetype tables are BANNON-AUTHORED (the decompile ships no defaults —
// see native/include/bannon_cpu_logic_tables.h). UBannonAIBrain consults this
// object for its decisions.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once

#include "CoreMinimal.h"
#include "UObject/NoExportTypes.h"
#include "BannonCpuLogic.generated.h"

// Situations, in native bannon::CpuSituation order. Do not reorder.
UENUM(BlueprintType)
enum class EBannonCpuSituation : uint8
{
	Standing         UMETA(DisplayName="Standing"),
	Far              UMETA(DisplayName="Far"),
	Grapple          UMETA(DisplayName="Front Grapple"),
	BackGrapple      UMETA(DisplayName="Back Grapple"),
	HammerThrough    UMETA(DisplayName="Irish Whip"),
	Down             UMETA(DisplayName="Down"),
	DownCenter       UMETA(DisplayName="Down Near Center"),
	DownNearCorner   UMETA(DisplayName="Down Near Corner"),
	Stun             UMETA(DisplayName="Opponent Dazed"),
	StunCenter       UMETA(DisplayName="Dazed Near Center"),
	StunNearCorner   UMETA(DisplayName="Dazed Near Corner"),
	LeanOnCorner     UMETA(DisplayName="Lean On Corner"),
	FaceLock         UMETA(DisplayName="Face Lock"),
	BackMount        UMETA(DisplayName="Back Mount"),
	GuardPosition    UMETA(DisplayName="Guard Position"),
	BackReversal     UMETA(DisplayName="Back Reversal"),
	OpponentOut      UMETA(DisplayName="Opponent Out Of Ring"),
	Performance      UMETA(DisplayName="Performance")
};

// Opponent damage tiers, in native bannon::CpuDamageTier order. Fatal is the
// LHF system's bottom tier (HP below 18%): Down / Stun / DownNearCorner /
// StunNearCorner read it. Appended after Critical so existing values keep
// their numbers.
UENUM(BlueprintType)
enum class EBannonCpuDamageTier : uint8
{
	Sml      UMETA(DisplayName="Small Damage"),
	Med      UMETA(DisplayName="Medium Damage"),
	Lrg      UMETA(DisplayName="Large Damage"),
	Critical UMETA(DisplayName="Critical"),
	Fatal    UMETA(DisplayName="Fatal")
};

// Move sizes, in native bannon::CpuMoveSize order.
UENUM(BlueprintType)
enum class EBannonCpuMoveSize : uint8
{
	Sml    UMETA(DisplayName="Small"),
	Med    UMETA(DisplayName="Medium"),
	Big    UMETA(DisplayName="Big"),
	SmlMed UMETA(DisplayName="Small+Medium")
};

// Default-table archetypes, in native bannon::CpuArchetype order. Do not reorder.
UENUM(BlueprintType)
enum class EBannonCpuArchetype : uint8
{
	Balanced   UMETA(DisplayName="Balanced"),
	Powerhouse UMETA(DisplayName="Powerhouse"),
	Technician UMETA(DisplayName="Technician"),
	Brawler    UMETA(DisplayName="Brawler"),
	HighFlyer  UMETA(DisplayName="High Flyer"),
	Luchador   UMETA(DisplayName="Luchador"),
	Striker    UMETA(DisplayName="Striker"),
	Shooter    UMETA(DisplayName="Shooter")
};

// One move slot in a logic row: a move id + its percentage weight (0-100).
// MoveID is a moveset slot id (DT_BannonMovesetSlots_2K) or an ACT_* behaviour
// the AI controller executes directly (ACT_Grapple, ACT_None, ...).
USTRUCT(BlueprintType)
struct FBannonCpuLogicSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName MoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Weight = 0;
};

// One logic row: what to do in one situation at one damage tier. The tier here
// is the ROW KEY (see native cpuTableRowTier): 2-row situations key their rows
// Sml/Lrg (LMH) or Sml/Fatal (LHF); untiered rows key Sml.
USTRUCT(BlueprintType)
struct FBannonCpuLogicRow
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") EBannonCpuSituation Situation = EBannonCpuSituation::Standing;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") EBannonCpuDamageTier DamageTier = EBannonCpuDamageTier::Sml;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") TArray<FBannonCpuLogicSlot> Slots;
};

// One priority chain link: after TriggerMoveID HITS, do FollowMoveID with
// ChancePct% (below the High tier) or ChancePctHigh% (at High / Fatal).
USTRUCT(BlueprintType)
struct FBannonCpuPriorityLink
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName TriggerMoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName FollowMoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 ChancePct = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 ChancePctHigh = 0;
};

// The personality traits (0-100 each). Ukemi is per damage tier (Low/Med/High),
// matching the decompile's three breakFall values; the rest are the editor's
// eight traits. Defaults are the Balanced archetype's values.
USTRUCT(BlueprintType)
struct FBannonCpuPersonality
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 UkemiLow = 30;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 UkemiMed = 50;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 UkemiHigh = 70;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Showmanship = 50;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Discretion = 70;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Flexibility = 90;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Cooperation = 50;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 OutsideReturn = 40;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Touchwork = 70;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Weapons = 5;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 SecondInterference = 5;
};

UCLASS()
class BANNONCORE_API UBannonCpuLogic : public UObject
{
	GENERATED_BODY()

public:
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic")
	TArray<FBannonCpuLogicRow> Rows;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic")
	TArray<FBannonCpuPriorityLink> PriorityLinks;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic")
	FBannonCpuPersonality Personality;

	// Fill Rows + PriorityLinks + Personality from a default archetype table
	// (native bannon_cpu_logic_tables.h). Overwrites any hand-edited rows.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	void LoadArchetypeDefaults(EBannonCpuArchetype Archetype);

	// The main decision: which move to do now. Priority chains fire first (a
	// sequenced follow-up beats the table, and only when the last move HIT);
	// otherwise the matching row is rolled with the 0-99 LotOption lottery.
	// Returns None when there is no row or no weighted slot. The returned
	// FName is a moveset slot id or an ACT_* behaviour name.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	FName DecideMove(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID, bool bLastMoveHit) const;

	// Which damage tier an opponent is in, from their HP fraction. The tier
	// SYSTEM depends on the situation (LMH for most, LHF for Down/Stun rows).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	EBannonCpuDamageTier GetDamageTier(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical) const;

	// King's Road pacing: is this move size appropriate at this damage tier?
	// BANNON-ORIGINAL (no decompile basis found) — see the native header.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool MoveSizeFitsTier(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const;

	// Extra reversal chance for jumping the gun with a big move too early.
	// BANNON-ORIGINAL (no decompile basis found).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	float CounterRiskForSize(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const;

	// Finisher damage multiplier after N uses in the same match (decays 0.85x).
	// BANNON-ORIGINAL (no decompile basis found).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	float FinisherDamageScale(int32 TimesUsedThisMatch) const;

	// --- personality decisions (native bannon_cpu_logic.h) ---
	// Ukemi: does the wrestler purposely take the fall instead of reversing?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool UkemiTakeFall(EBannonCpuDamageTier Tier) const;

	// Does the wrestler break the rules (bite, eye poke, weapon shot)?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool RuleBreakAttempt(float OpponentHpFrac) const;

	// Is the wrestler gassed enough to seek a breather? BreathPoints is the
	// fighter's current breath meter (0-65535 scale, like Fire Pro's BP).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool SeeksBreath(int32 BreathPoints) const;

	// The count (1-20) the wrestler re-enters on, or 21 = counted out.
	// Deterministic: (100 - OutsideReturn)/5 + 1, from the decompile.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	int32 OutsideReturnCount() const;

	// Seconds until the wrestler tags out (base 89s + touchwork + random ±37s).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	float TagOutTimeSeconds() const;

	// Should the wrestler tag out now, on the HP+SP margin vs their partner?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool ShouldTagOutByHpSp(float OwnHpSp, float PartnerHpSp) const;

	// Does the wrestler grab a weapon? Only after being down 64+ frames.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool GrabWeapon(int32 DownFrames) const;

	// Does the second interfere? Heels only, and only when SecondInterference > 50.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool InterfereAsSecond(bool bIsHeel) const;

	// Does the wrestler cut off the opponent's tag attempt?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool ShouldCutOffTag() const;

	// Does the wrestler go for a double-team with their partner?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool ShouldDoubleTeam() const;

	// Flexibility level 0-3 (flexibility / 33): which shoot-style counters unlock.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	int32 FlexibilityLevel() const;

	// Does the wrestler adapt to a shoot-style opponent this exchange?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool AdaptToShootStyle(bool bShootStyleOpponent) const;

private:
	// The row for (situation, tier), applying the native row-tier fallback
	// (2-row situations share rows across tiers; Standing shares Far).
	const FBannonCpuLogicRow* FindRow(EBannonCpuSituation Situation, EBannonCpuDamageTier Tier) const;
};
