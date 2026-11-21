// Copyright BANNON.
// CPU Logic: the Fire Pro-style situation AI, as editable UE data.
//
// A CPU wrestler decides what to do from per-SITUATION percentage tables, split
// by how hurt the OPPONENT is (small / medium / large damage, critical), plus
// nine PERSONALITY traits and PRIORITY CHAINS that sequence one move into the
// next. This UObject holds the tables; the math lives in native/include/
// bannon_cpu_logic.h (engine-agnostic, ctest-verified) and this class calls into
// it wherever the types line up. The weighted pick and the chain lookup run here
// instead, because Bannon move ids are FNames and the native header uses ints —
// the algorithm is the same one (see the native header's pickFromRow /
// followPriorityChain), adapted to the id type, not a second system.
//
// Sources: the Fire Pro decompile's AIOpt_* situation list (filenames, in
// mhvnsnt/game-reverse-engineering) + the game's public CPU Logic documentation
// (see docs/MDICKIE_UE_MAP.md §CPU-AI). No decompiled code is copied anywhere
// in this system. UBannonAIBrain consults this object for its decisions.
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

// Opponent damage tiers, in native bannon::CpuDamageTier order.
UENUM(BlueprintType)
enum class EBannonCpuDamageTier : uint8
{
	Sml      UMETA(DisplayName="Small Damage"),
	Med      UMETA(DisplayName="Medium Damage"),
	Lrg      UMETA(DisplayName="Large Damage"),
	Critical UMETA(DisplayName="Critical")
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

// One move slot in a logic row: a move id + its percentage weight (0-100).
USTRUCT(BlueprintType)
struct FBannonCpuLogicSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName MoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Weight = 0;
};

// One logic row: what to do in one situation at one damage tier.
USTRUCT(BlueprintType)
struct FBannonCpuLogicRow
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") EBannonCpuSituation Situation = EBannonCpuSituation::Standing;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") EBannonCpuDamageTier DamageTier = EBannonCpuDamageTier::Sml;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") TArray<FBannonCpuLogicSlot> Slots;
};

// One priority chain link: after TriggerMoveID, do FollowMoveID with ChancePct%.
USTRUCT(BlueprintType)
struct FBannonCpuPriorityLink
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName TriggerMoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic") FName FollowMoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 ChancePct = 0;
};

// The nine personality traits (0-100 each). Defaults are the public guides'
// sane baselines.
USTRUCT(BlueprintType)
struct FBannonCpuPersonality
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CpuLogic", meta=(ClampMin="0", ClampMax="100")) int32 Ukemi = 25;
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

	// The main decision: which move to do now. Priority chains fire first (a
	// sequenced follow-up beats the table); otherwise the matching row is rolled.
	// Returns None when there is no row or no weighted slot.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	FName DecideMove(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID) const;

	// Which damage tier an opponent is in, from their HP fraction.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	EBannonCpuDamageTier GetDamageTier(float OpponentHpFrac, bool bOpponentTookCritical) const;

	// King's Road pacing: is this move size appropriate at this damage tier?
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool MoveSizeFitsTier(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const;

	// Extra reversal chance for jumping the gun with a big move too early.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	float CounterRiskForSize(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const;

	// Finisher damage multiplier after N uses in the same match (decays 0.85x).
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	float FinisherDamageScale(int32 TimesUsedThisMatch) const;

	// --- personality decisions (native bannon_cpu_logic.h) ---
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool UkemiDeclineReversal() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool DiveAllowedNow(EBannonCpuDamageTier Tier) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool TakeBreather() const;

	// The count (1-20) the wrestler re-enters on, or 21 = counted out.
	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	int32 OutsideReturnCount() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool ShouldTagOut() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool GrabWeapon() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|CpuLogic")
	bool InterfereAsSecond() const;

private:
	const FBannonCpuLogicRow* FindRow(EBannonCpuSituation Situation, EBannonCpuDamageTier Tier) const;
};
