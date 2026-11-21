// Copyright BANNON.
// The arena: elevated ring deck + 4 posts + turnbuckles + verlet-style ropes + the bowl/crowd. Meshes
// come from the Tripo environment set (assets/reference/env_snapshots seeds) as Static/Skeletal meshes;
// ring-post/step/table impacts are live surfaces (native env-contact + tableImpact laws). Ropes stay a
// lightweight physics constraint chain (the one thing kept procedural, like the web verlet ropes).
#pragma once

#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "BannonDynamicRope.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_arena.h"
THIRD_PARTY_INCLUDES_END

#include "BannonArena.generated.h"

class UStaticMeshComponent;
class UBannonTurnbuckleDeformationPhysics;
class UBannonDynamicObjectShattering;
class UBannonDestructibleAnnounceTables;

// Deck layer (Create-A-Ring, W5 P6). Mirrors native RingLayerKind in bannon_arena.h.
UENUM(BlueprintType)
enum class EBannonRingLayerKind : uint8 { Mat, Boards, Wire };

/** The verdict of a fall onto the deck layer. */
USTRUCT(BlueprintType)
struct FBannonRingImpact
{
	GENERATED_BODY()

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Arena") float Damage = 0.0f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Arena") float BleedRisk = 0.0f;
};

// ring theme — mirrors the web engine's arenaIdx (0 fire / 1 cold / 2 void).
UENUM(BlueprintType)
enum class EBannonRingTheme : uint8 { Fire, Cold, Void };

// Which containment law the arena runs. Wrestling is a BOUNDED ring — the ropes push bodies back in,
// which is what makes rope-running and the rebound exist at all. God Within is an OPEN stage with a
// soft outer wall and free traversal. bannon_arena.h has carried both since it was written and
// nothing in Unreal ever called it, so UE bodies had no ring boundary of any kind: no ropes, no
// rebound, no stage edge. Every body simply kept going.
UENUM(BlueprintType)
enum class EBannonArenaMode : uint8 { Ring4, Ring6, Open };

// EXACT ring palette carried over from the Three.js ring (BANNON_v150.html buildArena) so the upgraded
// high-fidelity ring reads identical — same accent, deck, post, mat, pad colors, per the owner's ask to
// "keep all the colors and the Bannon logo ... just like our three.js ring but better fidelity."
// Hex values are the literal ones from buildArena()/buildRingMatTexture() (documented per field).
USTRUCT(BlueprintType)
struct FBannonRingColors
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FColor Floor  = FColor(0x2a,0x1a,0x14);  // fire floorCol 0x2a1a14
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FColor Accent = FColor(0xff,0x45,0x00);  // fire accentCol 0xff4500 (ropes/pads/outline/logo)
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FColor Deck   = FColor(0x26,0x26,0x2e);  // ring deck 0x26262e
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FColor Post   = FColor(0x88,0x88,0x94);  // chrome post 0x888894 (metal 0.95, rough 0.12)
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FColor MatBase= FColor(0x2c,0x24,0x20);  // mat canvas base #2c2420

	// theme presets matching arenaIdx (fire default; cold blue; void purple).
	static FBannonRingColors ForTheme(EBannonRingTheme T)
	{
		FBannonRingColors C;
		if (T == EBannonRingTheme::Cold) { C.Floor=FColor(0x22,0x33,0x44); C.Accent=FColor(0x00,0xbb,0xff); C.MatBase=FColor(0x1e,0x28,0x30); }
		else if (T == EBannonRingTheme::Void) { C.Floor=FColor(0x11,0x11,0x22); C.Accent=FColor(0x99,0x66,0xff); C.MatBase=FColor(0x0c,0x0a,0x18); }
		return C;
	}
};

UCLASS()
class BANNONCORE_API ABannonArena : public AActor
{
	GENERATED_BODY()

public:
	ABannonArena();

	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") UStaticMeshComponent* Deck = nullptr;   // elevated ring platform
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") UStaticMeshComponent* Mat  = nullptr;   // canvas w/ the BANNON center logo
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") TArray<UStaticMeshComponent*> Posts;     // 4 chrome corner posts
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") TArray<UStaticMeshComponent*> Pads;       // 12 accent turnbuckle pads

	// The turnbuckle physics (W5): pads, deformation, exposed steel. Created here in C++
	// (it was BlueprintSpawnableComponent-only with no C++ attachment); the corner-trap
	// state machines find it on this actor. Arena is set to this in the constructor.
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") UBannonTurnbuckleDeformationPhysics* Turnbuckle = nullptr;

	UBannonTurnbuckleDeformationPhysics* GetTurnbuckle() const { return Turnbuckle; }

	// Dynamic object shattering (W5, P5): light tubes + breakables. The environment
	// owns breakables, so the component lives here; the resolver calls it from
	// ResolveLightTubeHit.
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") UBannonDynamicObjectShattering* Shattering = nullptr;

	UBannonDynamicObjectShattering* GetShattering() const { return Shattering; }

	// Create-A-Ring (W5, P6): each side's ropes + the deck layer. The arena builds
	// one verlet rope per side in the constructor and applies the side configs in
	// BeginPlay (so Blueprint edits to RingSides land on the ropes).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	TArray<EBannonRingSideKind> RingSides;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	EBannonRingLayerKind RingLayer = EBannonRingLayerKind::Mat;

	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena")
	TArray<UBannonDynamicRope*> Ropes;

	// Destructible announce tables (W5, P6): the 250 N flimsy tables at ringside
	// (the arena's TableImpact is the 350 N ring-table path).
	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena")
	UBannonDestructibleAnnounceTables* AnnounceTables = nullptr;

	UBannonDestructibleAnnounceTables* GetAnnounceTables() const { return AnnounceTables; }

	/** The rope for a side (0..3, N/E/S/W). Null when the index is out of range. */
	UFUNCTION(BlueprintPure, Category="Bannon|Arena")
	UBannonDynamicRope* GetRopeForSide(int32 SideIndex) const;

	/** The configured side kind (Normal when the index is out of range). */
	UFUNCTION(BlueprintPure, Category="Bannon|Arena")
	EBannonRingSideKind GetRingSide(int32 SideIndex) const;

	/** The deck-layer impact for a fall onto this ring (mat absorbs, boards sting,
	 * wire netting cuts). FallVel is cm/s (UE units). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	FBannonRingImpact RingLayerImpact(float FallVelCmPerSec, float MassKg) const;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") EBannonRingTheme Theme = EBannonRingTheme::Fire;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") FBannonRingColors Colors;

	// the mat albedo (BANNON center logo baked in) — matches the web buildRingMatTexture output.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") FString MatTexturePath = TEXT("assets/ring/bannon_mat_fire.png");
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") FString MatLogoPath    = TEXT("assets/ring/bannon_mat_logo.png");

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") float RingHalfExtent = 350.f;  // cm, ~7m ring
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") int32 RopeSegments = 24;

	// (re)apply the theme's exact colors onto the deck/mat/post/pad materials (dynamic material
	// instances). Call after building or when the theme changes so the ring matches the web palette.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	void ApplyThemeColors();

	// a body driven into a ring post at speed -> velocity-scaled impact damage (native env-contact law).
	// Returns damage; 0 if the hit was too soft. Post index 0..3.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	float PostImpact(int32 PostIndex, FVector BodyVel, FVector BodyPos) const;

	// TLC table under a falling body: shatter past 350N -> big poise shock + localized spine damage.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	bool TableImpact(float VictimMassKg, float DownVelY, float& OutPoiseShock, float& OutSpineDamage) const;

	// ── CONTAINMENT (bannon_arena.h) ─────────────────────────────────────────────────────────
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") EBannonArenaMode Mode = EBannonArenaMode::Ring4;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") float RopeHeight = 120.f;   // cm, top rope
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") float OpenHalfExtent = 3000.f; // cm, God Within stage
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") float Restitution = 0.35f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") float DeckHeight = 0.f;     // cm, mat plane

	// Clamp a body to the environment and rebound it. Returns true if it HIT a bound, which is the
	// signal a rope-run rebound / stage-edge slam should key off. In/out by reference so the caller
	// writes the corrected transform straight back onto the body.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	bool Contain(UPARAM(ref) FVector& Pos, UPARAM(ref) FVector& Vel) const;

	// Is this position outside the ring footprint (i.e. on the apron/floor)? Ring modes only; an
	// open stage has no outside.
	UFUNCTION(BlueprintPure, Category="Bannon|Arena")
	bool IsOutsideRing(FVector Pos) const;

	// World position of a corner post, 0..3. Corner order matches the Posts array.
	UFUNCTION(BlueprintPure, Category="Bannon|Arena")
	FVector GetPostLocation(int32 PostIndex) const;

	// Nearest corner post to a position, with the distance out. -1 if there are no posts (open stage).
	UFUNCTION(BlueprintPure, Category="Bannon|Arena")
	int32 NearestPost(FVector Pos, float& OutDistance) const;

protected:
	// Applies the RingSides config to the four ropes (so Blueprint edits land).
	virtual void BeginPlay() override;

private:
	// build the native arena from the actor's own properties, so the UE ring dimensions and the law
	// that contains bodies can never disagree — the class of bug that put BANNON_BUCKLES at +/-100
	// units in a +/-3.5 metre ring.
	bannon::Arena MakeNativeArena() const;
};
