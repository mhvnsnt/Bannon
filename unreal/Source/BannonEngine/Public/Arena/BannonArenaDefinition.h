// Copyright BANNON.
// BANNON ARENA CREATOR — data model.
//
// One UBannonArenaDefinition = one complete venue, split into the same modular categories a 2K-style
// arena creator exposes (venue shell, stage, titantron, mini-trons, ramp, ring, ringside, lighting,
// crowd, ribbons/signage, props), plus Bannon's own branding/canon/legacy blocks. Every size is a
// real-world measurement in centimetres (UE units). Every mesh/material/texture is a soft pointer, so a
// definition is fully authorable before any art exists and art can be dropped into a slot later without
// touching code. ABannonArenaBuilder (BannonArenaBuilder.h) assembles the level from a definition.
//
// The whole payload lives in FBannonArenaSpec so it round-trips 1:1 with the JSON files under
// unreal/Content/Data/Arenas/*.json through FJsonObjectConverter (UBannonArenaJsonLibrary). Colours are
// stored as "#rrggbb" strings in the spec for that reason; ToLinear() converts them at build time.
//
// See docs/arenas/ARENA_CREATOR_DESIGN.md for the category map, the real-world dimension sources, and
// how each legacy web arena (BANNON_v150.html ARENA_PRESETS / PROMO_VIBES / ARENAS / ENVS) maps in.
#pragma once

#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonArenaDefinition.generated.h"

class UStaticMesh;
class UMaterialInterface;
class UTexture2D;
class UMediaSource;
class USoundBase;
class UWorld;

// ── enums ──────────────────────────────────────────────────────────────────────────────────────────

// Venue shell size class. 2K exposes ~10 fixed venue shells of different capacity; Bannon's web build
// had six economy venues (The Armory 2.5k … The Dome 42k) plus outdoor/backyard/underground types.
UENUM(BlueprintType)
enum class EBannonVenueSize : uint8
{
	Club,        // ~400 (Underground Club)
	Backyard,    // outdoor DIY, ~600 (Backlot Yard / Sandlot)
	Warehouse,   // indie industrial space
	Hall,        // ~2,500 (The Armory / territory halls)
	Gym,         // developmental training building
	Dojo,        // shoot-style / strong-style training hall
	Arena,       // ~8,000–18,000 (Civic Center / Grand Arena)
	Stadium,     // ~42,000+ (The Dome)
	Cage,        // MMA-style cage venue
	Cathedral,   // Stick-Up cult church
	Neon,        // Neon Olympus cyber venue
	Outdoor,     // street / lot / island exterior
	Void         // abstract no-building stage (VOID DOJO)
};

// Ring enclosure shape. Ropes for a standard ring; Fence for an MMA-style cage; None = no ring.
UENUM(BlueprintType)
enum class EBannonRingShape : uint8 { FourSided, SixSided, Octagon, None };

UENUM(BlueprintType)
enum class EBannonRopeType : uint8 { TapedRope, SteelCable, BarbedWire, Fence, None };

// 2K labels the four ring sides by what they face. Bannon keeps the same convention for ropes/aprons.
UENUM(BlueprintType)
enum class EBannonRingSide : uint8 { Stage, Hardcam, Announce, Crowd };

UENUM(BlueprintType)
enum class EBannonBarricadeStyle : uint8
{
	Broadcast,   // solid padded panel wall with LED top (web 'broadcast')
	Guardrail,   // ECW/indie steel railing, tilts and knocks over (web 'guardrail')
	LED,         // full LED barricade (2K26 added LED barricades)
	Cage,        // cage fence perimeter (web 'cage')
	Rope,        // rope/stanchion line (backyard / gym)
	None
};

// What an LED surface plays. Mirrors the 2K "LED display options" (movie / always custom / entrance
// custom / off) per screen.
UENUM(BlueprintType)
enum class EBannonLedMode : uint8 { Off, ShowMovie, AlwaysCustom, EntranceCustom, Superstar };

// Ringside layout presets (2K24 added three: announce table + timekeeper, square without timekeeper,
// square with timekeeper). Bannon adds None for backyard/void.
UENUM(BlueprintType)
enum class EBannonRingsideLayout : uint8 { AnnounceAndTimekeeper, SquareNoTimekeeper, SquareWithTimekeeper, None };

// Atmosphere preset carried from the web PROMO_VIBES.mood strings.
UENUM(BlueprintType)
enum class EBannonArenaMood : uint8
{
	Arena, Broadcast, Underground, StrongStyle, Hijacked, Festival, Cold, Shoot, Backyard, MMA, Smoky,
	Indie, Developmental, Cathedral, Glam, Neon, Fire, Ice, Void, Industrial
};

// ── image / part primitives ────────────────────────────────────────────────────────────────────────

// An image slot on any customizable surface. NativeResolution follows the 2K creator's canvas sizes
// (titantron/mini-tron/wall/stage panel 1024x512, header/apron/announce table 1024x256, ribbon 1024x128).
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaImage
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UTexture2D> Texture;
	// repo-relative source image (e.g. assets/ring/bannon_mat_logo.png) or a generator id such as
	// "gen:tron(label,tagline)" for textures the web build drew on a canvas at runtime.
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Source;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FIntPoint NativeResolution = FIntPoint(1024, 512);
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Tint = TEXT("#ffffff");
};

// One modular piece: optional mesh/material override, local offset, colours, image, LED behaviour.
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaPart
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName PartId;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bEnabled = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UStaticMesh> Mesh;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UMaterialInterface> Material;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector OffsetCm = FVector::ZeroVector;     // relative to the slot anchor
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FRotator Rotation = FRotator::ZeroRotator;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector SizeCm = FVector::ZeroVector;       // 0 = use the slot default
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString PrimaryColor = TEXT("#202024");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString SecondaryColor = TEXT("#000000");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Emissive = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaImage Image;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonLedMode Led = EBannonLedMode::Off;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UMediaSource> Movie;
};

// ── category slots ─────────────────────────────────────────────────────────────────────────────────

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonVenueSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonVenueSize Size = EBannonVenueSize::Arena;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName ShellId;                    // venues/*.json id
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UWorld> ShellLevel; // streamed sub-level
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 Capacity = 8000;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector2D FloorSizeCm = FVector2D(4000.f, 3000.f);
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float CeilingHeightCm = 2400.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString FloorColor = TEXT("#2a1a14");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString BackgroundColor = TEXT("#0a0a10");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIndoor = true;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonStageSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bEnabled = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName TemplateId;
	// stage deck (width across, height off the arena floor, depth). Live-event set ~40ft x 20ft tall.
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector DeckSizeCm = FVector(1219.f, 122.f, 610.f);
	// distance from ring centre to the stage front edge, along the entrance axis (-X in UE).
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float DistanceFromRingCm = 2400.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Header;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonArenaPart> Walls;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonArenaPart> Panels;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart EntrancePortal;     // the gap/curtain wrestlers walk out of
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Deck;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonTronSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bEnabled = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector2D ScreenSizeCm = FVector2D(1676.f, 762.f);  // 55ft x 25ft
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BottomHeightCm = 400.f;     // screen bottom edge above the stage deck
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Screen;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Frame;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Label;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Tagline;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonMiniTronSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 Count = 2;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector2D ScreenSizeCm = FVector2D(600.f, 340.f);
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float LateralOffsetCm = 900.f;   // from the stage centreline
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BottomHeightCm = 250.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Screen;
	// center-hung cube tron above the ring (the web build's 4-sided hung tron)
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bCenterHung = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector2D CenterHungFaceCm = FVector2D(640.f, 360.f);
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float CenterHungHeightCm = 1500.f;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonRampSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bEnabled = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float WidthCm = 366.f;          // 12ft walkway
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float HeightAtStageCm = 122.f;   // meets the stage deck
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float HeightAtRingCm = 30.f;     // drops toward the floor near the steps
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float GapToApronCm = 180.f;      // ramp end to ring apron
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Surface;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart LedEdges;      // LED edge strips
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonArenaPart> SideParts;  // pyro rails, side LED walls
};

// Rope tier heights are measured from the mat surface. 20ft standard: ropes 18in apart, top rope 8ft off
// the floor with a 40in mat height -> 50.8 / 96.5 / 142.2 cm.
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonRingSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonRingShape Shape = EBannonRingShape::FourSided;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float InsideRopesCm = 609.6f;     // 20ft
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float ApronWidthCm = 30.5f;       // 1ft
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float MatHeightCm = 101.6f;       // 40in
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<float> RopeHeightsCm = { 50.8f, 96.5f, 142.2f };
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float RopeDiameterCm = 3.2f;      // 1–1.5in
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonRopeType RopeType = EBannonRopeType::TapedRope;
	// per side x per tier colours (2K: Ringside / Cameraside / Announceside / Crowdside, top/mid/bottom)
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TMap<EBannonRingSide, FString> RopeColorBySide;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FString> RopeColorByTier;  // bottom..top, overrides side if set
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float PostDiameterCm = 15.2f;     // 6in
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float PostHeightAboveMatCm = 152.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Posts;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart PostLed;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart TurnbucklePads;  // 12 pads, colour + image
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bSingleCornerPad = false;    // one long pad per corner instead of 3
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Mat;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TMap<EBannonRingSide, FBannonArenaPart> Aprons;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart LedApron;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart SteelSteps;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float FenceHeightCm = 0.f;        // octagon/cage fence above mat
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonRingsideSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonBarricadeStyle BarricadeStyle = EBannonBarricadeStyle::Broadcast;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BarricadeDistanceFromRingCm = 244.f;  // >= 6ft (182.9cm) clearance
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BarricadeHeightCm = 107.f;            // >= 42in
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BarricadeCornerRadiusCm = 200.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float BarricadeSegmentCm = 150.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bBreakableCorners = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Barricade;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart BarricadeLed;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart FloorMat;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonRingsideLayout Layout = EBannonRingsideLayout::AnnounceAndTimekeeper;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 AnnounceTableCount = 1;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart AnnounceTable;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart AnnounceTableCover;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Fence;          // crowd-side fence behind the barricade
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonLightGroup
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Color = TEXT("#fff5e0");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float IntensityLumens = 20000.f;   // spot light output in lumens
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 Count = 1;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float HeightCm = 1100.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float ConeDeg = 30.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bMoving = false;            // sweeping broadcast heads
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bCastShadows = false;
};

// 2K: Arena Lighting (Ceiling / Ring / Stage) + Visual Condition (Hue / Fog / Contrast / Saturation).
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonLightingSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonArenaMood Mood = EBannonArenaMood::Arena;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonLightGroup Ceiling;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonLightGroup Ring;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonLightGroup Stage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonLightGroup Rim;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bLightingTruss = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float HueShift = 0.f;            // -1..1
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Fog = 0.2f;                // 0..1
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Contrast = 1.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Saturation = 1.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float AmbientIntensity = 0.55f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString AmbientColor = TEXT("#ffffff");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString FogColor = TEXT("#0a0a10");
	// mobile budget: how many of the above may be dynamic on Android/iOS (rest bake to stationary/static)
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 MobileDynamicLightBudget = 4;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonCrowdSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bEnabled = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Density = 0.85f;           // fraction of seats filled
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 SeatingTiers = 3;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float FirstRowDistanceFromBarricadeCm = 122.f;  // >= 4ft
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FString> Palette;         // shirt colours
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float SignFrequency = 0.1f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float PhoneLightFrequency = 0.05f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaImage ChairBack;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaImage ChairSeat;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FName> CrowdWeapons;      // items fans can hand over the rail
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bStanding = false;          // standing-room crowd (club/backyard)
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonSignageSlot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bRibbonBoards = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float RibbonHeightCm = 90.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaPart Ribbon;          // 1024x128 canvas
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonArenaPart> Banners; // hanging banners
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString ApronSkirtText;          // promotion name printed on the skirt
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonPropPlacement
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName PropId;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UStaticMesh> Mesh;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Source;                  // repo-relative GLB until imported
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector LocationCm = FVector::ZeroVector;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float YawDeg = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float Scale = 1.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bPhysics = false;           // breakable / pickable hazard
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaBranding
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName PromotionKey;               // web ARENA_PRESETS key
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Label;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Tagline;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Accent = TEXT("#ff7a1a");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Tron = TEXT("#ff7a1a");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Barricade = TEXT("#1a1a22");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Ramp = TEXT("#14100c");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Background = TEXT("#0c0a10");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString RealWorldParallel;
};

USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaCanon
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Source;                  // e.g. "Book 5: Level 99 (canon/05a_book5_level99_part1.md:35)"
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Notes;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bCanonOnly = false;         // exists in the books, not yet in the web build
};

// Snapshot of what the legacy Three.js build actually constructs for this arena, in its own units
// (metres, web scale). Kept so the rebuild can be checked against the original and nothing is lost.
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaLegacyWeb
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString File = TEXT("BANNON_v150.html");
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Builder;                 // buildArena / buildArenaStage / BANNON_ENVIRONMENTS
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString PresetKey;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 ThemeIndex = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FString Screenshot;              // docs/arenas/img/*.png
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TMap<FString, FString> Values;   // raw preset fields + measured web sizes
};

// The complete arena. JSON files map onto this struct field-for-field.
USTRUCT(BlueprintType)
struct BANNONENGINE_API FBannonArenaSpec
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 SchemaVersion = 1;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FName ArenaId;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FText DisplayName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaBranding Branding;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaCanon Canon;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonVenueSlot Venue;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonStageSlot Stage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonTronSlot Titantron;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonMiniTronSlot MiniTrons;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonRampSlot Ramp;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonRingSlot Ring;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonRingsideSlot Ringside;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonLightingSlot Lighting;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonCrowdSlot Crowd;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonSignageSlot Signage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonPropPlacement> Props;  // up to 128 prop points
	UPROPERTY(EditAnywhere, BlueprintReadWrite) FBannonArenaLegacyWeb LegacyWeb;
};

// The authored asset. Primary asset type "BannonArena" so the asset manager can list/stream every
// arena (register the type in DefaultGame.ini → PrimaryAssetTypesToScan once UE is installed).
UCLASS(BlueprintType)
class BANNONENGINE_API UBannonArenaDefinition : public UPrimaryDataAsset
{
	GENERATED_BODY()
public:
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena", meta=(ShowOnlyInnerProperties))
	FBannonArenaSpec Spec;

	// JSON file this asset was imported from (unreal/Content/Data/Arenas/<id>.json); reimport source.
	UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
	FString SourceJson;

	static const FPrimaryAssetType AssetType;

	virtual FPrimaryAssetId GetPrimaryAssetId() const override;

	// Ring geometry helpers in cm (UE world: ring centre at origin, mat top at Z = MatHeightCm).
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") float GetRingHalfExtentCm() const { return Spec.Ring.InsideRopesCm * 0.5f; }
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") float GetMatTopZCm() const { return Spec.Ring.MatHeightCm; }

	// Checks the spec against real-world ranges (ring 14–20ft, ropes ascending, barricade clearance
	// >= 6ft, barricade >= 42in, prop points <= 128) and returns human-readable warnings.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") TArray<FString> Validate() const;

	// "#rrggbb" → linear colour (sRGB decode). Falls back to magenta on a bad string so it is visible.
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") static FLinearColor ToLinear(const FString& Hex);
};
