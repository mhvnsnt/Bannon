// Copyright BANNON.
#include "Arena/BannonArenaBuilder.h"
#include "Arena/BannonArenaJsonLibrary.h"
#include "Components/SceneComponent.h"
#include "Components/StaticMeshComponent.h"
#include "Components/InstancedStaticMeshComponent.h"
#include "Components/SpotLightComponent.h"
#include "Engine/StaticMesh.h"
#include "Materials/MaterialInterface.h"
#include "Materials/MaterialInstanceDynamic.h"
#include "Misc/Paths.h"

namespace BannonArenaShapes
{
	// Engine basic shapes are 100cm on every axis (cylinder: 100cm diameter, 100cm tall, pivot centred).
	static const TCHAR* Cube     = TEXT("/Engine/BasicShapes/Cube.Cube");
	static const TCHAR* Cylinder = TEXT("/Engine/BasicShapes/Cylinder.Cylinder");
	static const TCHAR* Plane    = TEXT("/Engine/BasicShapes/Plane.Plane");
	static const TCHAR* Material = TEXT("/Engine/BasicShapes/BasicShapeMaterial.BasicShapeMaterial");  // has a "Color" vector param
}

ABannonArenaBuilder::ABannonArenaBuilder()
{
	PrimaryActorTick.bCanEverTick = false;
	Root = CreateDefaultSubobject<USceneComponent>(TEXT("ArenaRoot"));
	SetRootComponent(Root);
}

void ABannonArenaBuilder::BeginPlay()
{
	Super::BeginPlay();
	if (bBuildOnBeginPlay) { Rebuild(); }
}

void ABannonArenaBuilder::OnConstruction(const FTransform& Transform)
{
	Super::OnConstruction(Transform);
	if (bBuildInEditor && GetWorld() && !GetWorld()->IsGameWorld()) { Rebuild(); }
}

bool ABannonArenaBuilder::LoadFromJson(const FString& FileName)
{
	FString Err;
	const FString Path = FPaths::IsRelative(FileName) ? FPaths::Combine(UBannonArenaJsonLibrary::GetArenaDataDir(), FileName) : FileName;
	bHasLoadedSpec = UBannonArenaJsonLibrary::LoadArenaFile(Path, LoadedSpec, Err);
	if (!bHasLoadedSpec) { UE_LOG(LogTemp, Warning, TEXT("[BannonArena] %s"), *Err); }
	return bHasLoadedSpec;
}

const FBannonArenaSpec* ABannonArenaBuilder::ActiveSpec() const
{
	if (Definition) { return &Definition->Spec; }
	return bHasLoadedSpec ? &LoadedSpec : nullptr;
}

void ABannonArenaBuilder::ClearBuilt()
{
	for (UActorComponent* C : Built) { if (C) { C->DestroyComponent(); } }
	Built.Reset();
	DynamicLightsUsed = 0;
}

void ABannonArenaBuilder::Rebuild()
{
	ClearBuilt();
	if (!Definition && !ArenaJson.IsEmpty() && !bHasLoadedSpec) { LoadFromJson(ArenaJson); }
	const FBannonArenaSpec* S = ActiveSpec();
	if (!S) { return; }
	if (Definition)
	{
		for (const FString& W : Definition->Validate()) { UE_LOG(LogTemp, Warning, TEXT("[BannonArena:%s] %s"), *S->ArenaId.ToString(), *W); }
	}
	DynamicLightBudget = FMath::Max(0, S->Lighting.MobileDynamicLightBudget);
	BuildVenue(*S);
	BuildRing(*S);
	BuildRingside(*S);
	BuildStage(*S);
	BuildRamp(*S);
	BuildLighting(*S);
	BuildSignage(*S);
	BuildProps(*S);
}

// ── primitives ─────────────────────────────────────────────────────────────────────────────────────

UMaterialInstanceDynamic* ABannonArenaBuilder::MakeColorMID(UStaticMeshComponent* C, const FString& Hex, float Emissive)
{
	if (!C) { return nullptr; }
	UMaterialInterface* Base = C->GetMaterial(0);
	if (!Base) { Base = LoadObject<UMaterialInterface>(nullptr, BannonArenaShapes::Material); }
	if (!Base) { return nullptr; }
	UMaterialInstanceDynamic* MID = UMaterialInstanceDynamic::Create(Base, this);
	const FLinearColor Col = UBannonArenaDefinition::ToLinear(Hex);
	MID->SetVectorParameterValue(TEXT("Color"), Col);        // BasicShapeMaterial
	MID->SetVectorParameterValue(TEXT("BaseColor"), Col);    // production master materials
	MID->SetScalarParameterValue(TEXT("Emissive"), Emissive);
	C->SetMaterial(0, MID);
	return MID;
}

UStaticMeshComponent* ABannonArenaBuilder::AddPiece(const FName Name, const FBannonArenaPart* Part, const TCHAR* FallbackShape,
	const FVector& CenterCm, const FVector& SizeCm, const FRotator& Rot, const FString& FallbackColor)
{
	if (Part && !Part->bEnabled) { return nullptr; }
	UStaticMeshComponent* C = NewObject<UStaticMeshComponent>(this, MakeUniqueObjectName(this, UStaticMeshComponent::StaticClass(), Name));
	C->SetupAttachment(Root);
	const bool bOwnMesh = Part && !Part->Mesh.IsNull();
	UStaticMesh* Mesh = bOwnMesh ? Part->Mesh.LoadSynchronous() : LoadObject<UStaticMesh>(nullptr, FallbackShape);
	C->SetStaticMesh(Mesh);
	const FVector Size = (Part && !Part->SizeCm.IsNearlyZero()) ? Part->SizeCm : SizeCm;
	const FVector Center = CenterCm + (Part ? Part->OffsetCm : FVector::ZeroVector);
	// authored meshes are modelled at 1:1 cm; placeholders are 100cm unit shapes scaled to size
	C->SetRelativeTransform(FTransform((Part ? Part->Rotation : FRotator::ZeroRotator) + Rot, Center, bOwnMesh ? FVector::OneVector : Size / 100.f));
	C->SetMobility(EComponentMobility::Static);
	C->RegisterComponent();
	if (Part && !Part->Material.IsNull()) { C->SetMaterial(0, Part->Material.LoadSynchronous()); }
	else { MakeColorMID(C, Part ? Part->PrimaryColor : FallbackColor, Part ? Part->Emissive : 0.f); }
	Built.Add(C);
	return C;
}

UInstancedStaticMeshComponent* ABannonArenaBuilder::AddInstanced(const FName Name, const FBannonArenaPart* Part, const TCHAR* FallbackShape, const FString& FallbackColor)
{
	UInstancedStaticMeshComponent* C = NewObject<UInstancedStaticMeshComponent>(this, MakeUniqueObjectName(this, UInstancedStaticMeshComponent::StaticClass(), Name));
	C->SetupAttachment(Root);
	const bool bOwnMesh = Part && !Part->Mesh.IsNull();
	C->SetStaticMesh(bOwnMesh ? Part->Mesh.LoadSynchronous() : LoadObject<UStaticMesh>(nullptr, FallbackShape));
	C->SetMobility(EComponentMobility::Movable);   // barricade segments tilt / break at runtime
	C->RegisterComponent();
	if (Part && !Part->Material.IsNull()) { C->SetMaterial(0, Part->Material.LoadSynchronous()); }
	else { MakeColorMID(C, Part ? Part->PrimaryColor : FallbackColor, Part ? Part->Emissive : 0.f); }
	Built.Add(C);
	return C;
}

USpotLightComponent* ABannonArenaBuilder::AddSpot(const FName Name, const FBannonLightGroup& G, const FVector& PosCm, const FVector& TargetCm)
{
	USpotLightComponent* L = NewObject<USpotLightComponent>(this, MakeUniqueObjectName(this, USpotLightComponent::StaticClass(), Name));
	L->SetupAttachment(Root);
	L->SetRelativeLocation(PosCm);
	L->SetRelativeRotation((TargetCm - PosCm).Rotation());
	L->SetIntensityUnits(ELightUnits::Lumens);
	L->SetIntensity(G.IntensityLumens);
	L->SetLightColor(UBannonArenaDefinition::ToLinear(G.Color));
	L->SetOuterConeAngle(G.ConeDeg);
	L->SetInnerConeAngle(G.ConeDeg * 0.6f);
	L->SetAttenuationRadius(6000.f);
	L->SetCastShadows(G.bCastShadows);
	// mobile-first: only the first N lights stay movable; the rest are stationary so they can bake.
	const bool bDynamic = G.bMoving || DynamicLightsUsed < DynamicLightBudget;
	L->SetMobility(bDynamic ? EComponentMobility::Movable : EComponentMobility::Stationary);
	if (bDynamic) { ++DynamicLightsUsed; }
	L->RegisterComponent();
	Built.Add(L);
	return L;
}

// ── slots ──────────────────────────────────────────────────────────────────────────────────────────

void ABannonArenaBuilder::BuildVenue(const FBannonArenaSpec& S)
{
	const FBannonVenueSlot& V = S.Venue;
	// arena floor slab (top at Z = 0); a streamed ShellLevel replaces this when assigned
	if (V.ShellLevel.IsNull())
	{
		AddPiece(TEXT("VenueFloor"), nullptr, BannonArenaShapes::Cube, FVector(0, 0, -5.f), FVector(V.FloorSizeCm.X, V.FloorSizeCm.Y, 10.f), FRotator::ZeroRotator, V.FloorColor);
	}
}

void ABannonArenaBuilder::BuildRing(const FBannonArenaSpec& S)
{
	const FBannonRingSlot& R = S.Ring;
	if (R.Shape == EBannonRingShape::None) { return; }
	const float Half = R.InsideRopesCm * 0.5f;
	const float Deck = R.InsideRopesCm + 2.f * R.ApronWidthCm;
	const float MatZ = R.MatHeightCm;
	const FString Accent = S.Branding.Accent;

	// N-sided roped ring (SixSided, or Octagon with RopeType != Fence):
	// N corners, N sides x N tiers of ropes, N x 3 turnbuckle pads, and
	// steel steps on the two stage-side flat sides. Corners sit at
	// 2*PI*k/N from +X — the same flat-top orientation as the web GLBs
	// (build_sixsided_ring.py) and the procedural hex brick. The caged
	// octagon keeps the fence branch below (it returns before this).
	// The mat here is a circular placeholder (BasicShapes has no prism);
	// the true N-gon mat comes from the ring GLB in props[].
	if (R.Shape == EBannonRingShape::SixSided ||
		(R.Shape == EBannonRingShape::Octagon && R.RopeType != EBannonRopeType::Fence))
	{
		const int32 N = (R.Shape == EBannonRingShape::SixSided) ? 6 : 8;
		const float OuterR = Half + R.ApronWidthCm / FMath::Cos(PI / N);
		const float SideLen = 2.f * Half * FMath::Sin(PI / N);
		const float OuterSideLen = 2.f * OuterR * FMath::Sin(PI / N);
		const float OuterAp = OuterR * FMath::Cos(PI / N);
		const float SkirtH = MatZ - 10.f;
		// mat: circular stand-in, top flush at MatZ
		AddPiece(TEXT("RingMat"), &R.Mat, BannonArenaShapes::Cylinder, FVector(0, 0, MatZ - 5.f), FVector(2.f * OuterR, 2.f * OuterR, 10.f), FRotator::ZeroRotator, TEXT("#2c2420"));
		// apron skirt: one thin panel per side (same pattern as the cage
		// fence branch: box X = thickness, Y = length, yaw = side angle)
		for (int32 i = 0; i < N; ++i)
		{
			const float A = (PI * 2.f / N) * (i + 0.5f);
			const FVector Dir(FMath::Cos(A), FMath::Sin(A), 0);
			// Map the side to the nearest of the four 2K side keys
			// (Stage -X, Crowd +X, Hardcam +Y, Announce -Y).
			const float CA = FMath::Cos(A), SA = FMath::Sin(A);
			EBannonRingSide SideKey = EBannonRingSide::Crowd;
			float BestDot = CA;
			if (SA > BestDot) { BestDot = SA; SideKey = EBannonRingSide::Hardcam; }
			if (-CA > BestDot) { BestDot = -CA; SideKey = EBannonRingSide::Stage; }
			if (-SA > BestDot) { BestDot = -SA; SideKey = EBannonRingSide::Announce; }
			const FBannonArenaPart* P = R.Aprons.Find(SideKey);
			AddPiece(TEXT("Apron"), P, BannonArenaShapes::Cube, Dir * OuterAp + FVector(0, 0, SkirtH * 0.5f),
				FVector(2.f, OuterSideLen, SkirtH), FRotator(0, FMath::RadiansToDegrees(A), 0), TEXT("#0a0a0e"));
		}
		// posts at the N corners, just outside the rope polygon
		const float PostH = R.PostHeightAboveMatCm + MatZ;
		const float PX = Half + R.PostDiameterCm * 0.5f;
		for (int32 k = 0; k < N; ++k)
		{
			const float A = (PI * 2.f / N) * k;
			const FVector C(FMath::Cos(A) * PX, FMath::Sin(A) * PX, 0);
			AddPiece(TEXT("RingPost"), &R.Posts, BannonArenaShapes::Cylinder, C + FVector(0, 0, PostH * 0.5f), FVector(R.PostDiameterCm, R.PostDiameterCm, PostH), FRotator::ZeroRotator, TEXT("#888894"));
			if (R.bSingleCornerPad && R.RopeHeightsCm.Num() > 0)
			{
				const float Z0 = R.RopeHeightsCm[0], Z1 = R.RopeHeightsCm.Last();
				AddPiece(TEXT("CornerPad"), &R.TurnbucklePads, BannonArenaShapes::Cube, C * 0.97f + FVector(0, 0, MatZ + (Z0 + Z1) * 0.5f), FVector(22.f, 22.f, Z1 - Z0 + 25.f), FRotator(0, FMath::RadiansToDegrees(A) + 45.f, 0), Accent);
			}
			else
			{
				for (float Z : R.RopeHeightsCm)
				{
					AddPiece(TEXT("Turnbuckle"), &R.TurnbucklePads, BannonArenaShapes::Cube, C * 0.96f + FVector(0, 0, MatZ + Z), FVector(20.f, 20.f, 28.f), FRotator(0, FMath::RadiansToDegrees(A) + 45.f, 0), Accent);
				}
			}
		}
		// ropes: N sides x N tiers. Colour by tier overrides colour by side.
		// Cylinder axis is Z; FRotator(90, yaw, 0) lays it along yaw in XY.
		for (int32 k = 0; k < N; ++k)
		{
			const float A0 = (PI * 2.f / N) * k, A1 = (PI * 2.f / N) * (k + 1);
			const FVector P0(FMath::Cos(A0) * Half, FMath::Sin(A0) * Half, 0);
			const FVector P1(FMath::Cos(A1) * Half, FMath::Sin(A1) * Half, 0);
			const FVector Mid = (P0 + P1) * 0.5f;
			const float YawDeg = FMath::RadiansToDegrees(FMath::Atan2(P1.Y - P0.Y, P1.X - P0.X));
			for (int32 t = 0; t < R.RopeHeightsCm.Num(); ++t)
			{
				FString Col = Accent;
				// Rope colour by nearest cardinal side (see apron mapping above).
				const float MA = (A0 + A1) * 0.5f;
				const float MC = FMath::Cos(MA), MS = FMath::Sin(MA);
				EBannonRingSide RopeSide = EBannonRingSide::Crowd;
				float RBest = MC;
				if (MS > RBest) { RBest = MS; RopeSide = EBannonRingSide::Hardcam; }
				if (-MC > RBest) { RBest = -MC; RopeSide = EBannonRingSide::Stage; }
				if (-MS > RBest) { RBest = -MS; RopeSide = EBannonRingSide::Announce; }
				if (const FString* BySide = R.RopeColorBySide.Find(RopeSide)) { Col = *BySide; }
				if (R.RopeColorByTier.IsValidIndex(t) && !R.RopeColorByTier[t].IsEmpty()) { Col = R.RopeColorByTier[t]; }
				FBannonArenaPart RopePart; RopePart.PrimaryColor = Col; RopePart.Emissive = 0.f;
				AddPiece(TEXT("Rope"), &RopePart, BannonArenaShapes::Cylinder, Mid + FVector(0, 0, MatZ + R.RopeHeightsCm[t]),
					FVector(R.RopeDiameterCm, R.RopeDiameterCm, SideLen), FRotator(90.f, YawDeg, 0), Col);
			}
		}
		// steel steps: one 3-tread set centred on each of the two flat
		// sides flanking the stage corner (-X), tall end toward the ring.
		// (The web GLBs bake a single centred stage-side set instead;
		//  see BANNON_RING_NSIDED — the two-set square default is kept
		//  here for the UE path.)
		if (R.SteelSteps.bEnabled)
		{
			for (float Sy : { 1.f, -1.f })
			{
				const float A = PI + Sy * (PI / N);
				const FVector Dir(FMath::Cos(A), FMath::Sin(A), 0);
				for (int32 k = 0; k < 3; ++k)
				{
					const float H = MatZ * (k + 1) / 3.f;
					const float Out = OuterAp + 15.f + (2 - k) * 30.f;
					AddPiece(TEXT("SteelStep"), &R.SteelSteps, BannonArenaShapes::Cube,
						Dir * Out + FVector(0, 0, H * 0.5f), FVector(30.f, 90.f, H), FRotator(0, FMath::RadiansToDegrees(A), 0), TEXT("#5a5f66"));
				}
			}
		}
		return;
	}

	// mat (canvas over foam over boards): 10cm slab, top flush at MatZ
	AddPiece(TEXT("RingMat"), &R.Mat, BannonArenaShapes::Cube, FVector(0, 0, MatZ - 5.f), FVector(Deck, Deck, 10.f), FRotator::ZeroRotator, TEXT("#2c2420"));
	// apron skirt: four hanging panels from the mat edge to the floor
	const float SkirtH = MatZ - 10.f;
	const struct { EBannonRingSide Side; FVector Pos; FVector Size; } Skirts[] = {
		{ EBannonRingSide::Stage,    FVector(-Deck * 0.5f, 0, SkirtH * 0.5f), FVector(2.f, Deck, SkirtH) },
		{ EBannonRingSide::Crowd,    FVector( Deck * 0.5f, 0, SkirtH * 0.5f), FVector(2.f, Deck, SkirtH) },
		{ EBannonRingSide::Hardcam,  FVector(0,  Deck * 0.5f, SkirtH * 0.5f), FVector(Deck, 2.f, SkirtH) },
		{ EBannonRingSide::Announce, FVector(0, -Deck * 0.5f, SkirtH * 0.5f), FVector(Deck, 2.f, SkirtH) },
	};
	for (const auto& K : Skirts)
	{
		const FBannonArenaPart* P = R.Aprons.Find(K.Side);
		AddPiece(TEXT("Apron"), P, BannonArenaShapes::Cube, K.Pos, K.Size, FRotator::ZeroRotator, TEXT("#0a0a0e"));
	}
	if (R.Shape == EBannonRingShape::Octagon)
	{
		// cage: 8 fence panels on the circumscribed octagon, posts at the vertices
		const float Apothem = Half;
		const float SideLen = 2.f * Apothem * FMath::Tan(PI / 8.f);
		for (int32 i = 0; i < 8; ++i)
		{
			const float A = (PI / 4.f) * i;
			const FVector Dir(FMath::Cos(A), FMath::Sin(A), 0);
			AddPiece(TEXT("CageFence"), &R.Posts, BannonArenaShapes::Cube, Dir * Apothem + FVector(0, 0, MatZ + R.FenceHeightCm * 0.5f),
				FVector(3.f, SideLen, R.FenceHeightCm), FRotator(0, FMath::RadiansToDegrees(A), 0), TEXT("#1a1d22"));
		}
		// steel steps: the cage branch used to return before the steps
		// block below, so the octagon never got steps. Same two-set
		// placement as the square ring (stage side, -X).
		if (R.SteelSteps.bEnabled)
		{
			for (float Sy : { 1.f, -1.f })
			{
				for (int32 k = 0; k < 3; ++k)
				{
					const float H = MatZ * (k + 1) / 3.f;
					AddPiece(TEXT("SteelStep"), &R.SteelSteps, BannonArenaShapes::Cube,
						FVector(-(Deck * 0.5f + 45.f + (2 - k) * 30.f), Sy * (Half - 60.f), H * 0.5f), FVector(30.f, 90.f, H), FRotator::ZeroRotator, TEXT("#5a5f66"));
				}
			}
		}
		return;
	}
	// posts at the four corners, just outside the rope square
	const float PostH = R.PostHeightAboveMatCm + MatZ;
	const float PX = Half + R.PostDiameterCm * 0.5f;
	const FVector Corners[4] = { FVector(PX, PX, 0), FVector(-PX, PX, 0), FVector(-PX, -PX, 0), FVector(PX, -PX, 0) };
	for (const FVector& C : Corners)
	{
		AddPiece(TEXT("RingPost"), &R.Posts, BannonArenaShapes::Cylinder, C + FVector(0, 0, PostH * 0.5f), FVector(R.PostDiameterCm, R.PostDiameterCm, PostH), FRotator::ZeroRotator, TEXT("#888894"));
		// three turnbuckle pads per corner (or one long pad), at each rope tier
		if (R.bSingleCornerPad && R.RopeHeightsCm.Num() > 0)
		{
			const float Z0 = R.RopeHeightsCm[0], Z1 = R.RopeHeightsCm.Last();
			AddPiece(TEXT("CornerPad"), &R.TurnbucklePads, BannonArenaShapes::Cube, C * 0.97f + FVector(0, 0, MatZ + (Z0 + Z1) * 0.5f), FVector(22.f, 22.f, Z1 - Z0 + 25.f), FRotator(0, 45.f, 0), Accent);
		}
		else
		{
			for (float Z : R.RopeHeightsCm)
			{
				AddPiece(TEXT("Turnbuckle"), &R.TurnbucklePads, BannonArenaShapes::Cube, C * 0.96f + FVector(0, 0, MatZ + Z), FVector(20.f, 20.f, 28.f), FRotator(0, 45.f, 0), Accent);
			}
		}
	}
	// ropes: 4 sides x N tiers. Colour by tier overrides colour by side.
	const struct { EBannonRingSide Side; FVector Mid; bool bAlongY; } Sides[] = {
		{ EBannonRingSide::Stage,    FVector(-Half, 0, 0), true  }, { EBannonRingSide::Crowd,    FVector(Half, 0, 0), true },
		{ EBannonRingSide::Hardcam,  FVector(0,  Half, 0), false }, { EBannonRingSide::Announce, FVector(0, -Half, 0), false },
	};
	for (const auto& Sd : Sides)
	{
		for (int32 t = 0; t < R.RopeHeightsCm.Num(); ++t)
		{
			FString Col = Accent;
			if (const FString* BySide = R.RopeColorBySide.Find(Sd.Side)) { Col = *BySide; }
			if (R.RopeColorByTier.IsValidIndex(t) && !R.RopeColorByTier[t].IsEmpty()) { Col = R.RopeColorByTier[t]; }
			FBannonArenaPart RopePart; RopePart.PrimaryColor = Col; RopePart.Emissive = 0.f;
			// cylinder axis is Z; lay it along X (pitch 90) or Y (roll 90)
			const FRotator Lay = Sd.bAlongY ? FRotator(0, 0, 90.f) : FRotator(90.f, 0, 0);
			AddPiece(TEXT("Rope"), &RopePart, BannonArenaShapes::Cylinder, Sd.Mid + FVector(0, 0, MatZ + R.RopeHeightsCm[t]),
				FVector(R.RopeDiameterCm, R.RopeDiameterCm, R.InsideRopesCm), Lay, Col);
		}
	}
	// steel steps at the two stage-side corners: 3 treads up to the apron
	if (R.SteelSteps.bEnabled)
	{
		for (float Sy : { 1.f, -1.f })
		{
			for (int32 k = 0; k < 3; ++k)
			{
				const float H = MatZ * (k + 1) / 3.f;
				AddPiece(TEXT("SteelStep"), &R.SteelSteps, BannonArenaShapes::Cube,
					FVector(-(Deck * 0.5f + 45.f + (2 - k) * 30.f), Sy * (Half - 60.f), H * 0.5f), FVector(30.f, 90.f, H), FRotator::ZeroRotator, TEXT("#5a5f66"));
			}
		}
	}
}

void ABannonArenaBuilder::BuildRingside(const FBannonArenaSpec& S)
{
	const FBannonRingsideSlot& K = S.Ringside;
	const float DeckHalf = S.Ring.InsideRopesCm * 0.5f + S.Ring.ApronWidthCm;
	if (K.FloorMat.bEnabled)
	{
		AddPiece(TEXT("FloorMat"), &K.FloorMat, BannonArenaShapes::Cube, FVector(0, 0, 1.f), FVector((DeckHalf + K.BarricadeDistanceFromRingCm) * 2.f, (DeckHalf + K.BarricadeDistanceFromRingCm) * 2.f, 2.f), FRotator::ZeroRotator, TEXT("#1a1a1e"));
	}
	if (K.BarricadeStyle != EBannonBarricadeStyle::None)
	{
		// square perimeter with rounded corners, gap on the stage side for the ramp
		UInstancedStaticMeshComponent* Seg = AddInstanced(TEXT("Barricade"), &K.Barricade, BannonArenaShapes::Cube, S.Branding.Barricade);
		const float B = DeckHalf + K.BarricadeDistanceFromRingCm;
		const float Inner = B - K.BarricadeCornerRadiusCm;
		const float SegL = FMath::Max(50.f, K.BarricadeSegmentCm);
		const float RampHalf = S.Ramp.bEnabled ? S.Ramp.WidthCm * 0.5f + 60.f : 0.f;
		const FVector SegScale(SegL / 100.f, 0.12f, K.BarricadeHeightCm / 100.f);
		auto Put = [&](const FVector& P, float YawDeg) { Seg->AddInstance(FTransform(FRotator(0, YawDeg, 0), P + FVector(0, 0, K.BarricadeHeightCm * 0.5f), SegScale)); };
		for (float t = -Inner; t <= Inner; t += SegL)
		{
			Put(FVector(B, t, 0), 90.f);                                  // crowd side
			Put(FVector(t, B, 0), 0.f); Put(FVector(t, -B, 0), 0.f);      // hard cam / announce sides
			if (FMath::Abs(t) > RampHalf) { Put(FVector(-B, t, 0), 90.f); } // stage side, ramp gap
		}
		const FVector2D CornerC[4] = { {Inner, Inner}, {-Inner, Inner}, {-Inner, -Inner}, {Inner, -Inner} };
		for (int32 c = 0; c < 4; ++c)
		{
			for (int32 n = 0; n < 4; ++n)
			{
				const float A = (PI * 0.5f) * c + (PI * 0.5f) * (n + 0.5f) / 4.f;
				const FVector P(CornerC[c].X + K.BarricadeCornerRadiusCm * FMath::Cos(A), CornerC[c].Y + K.BarricadeCornerRadiusCm * FMath::Sin(A), 0);
				Put(P, FMath::RadiansToDegrees(A) + 90.f);
			}
		}
	}
	if (K.Layout != EBannonRingsideLayout::None)
	{
		for (int32 i = 0; i < FMath::Max(0, K.AnnounceTableCount); ++i)
		{
			AddPiece(TEXT("AnnounceTable"), &K.AnnounceTable, BannonArenaShapes::Cube,
				FVector(-120.f + i * 260.f, -(DeckHalf + K.BarricadeDistanceFromRingCm * 0.55f), 38.f), FVector(240.f, 75.f, 76.f), FRotator::ZeroRotator, TEXT("#16161a"));
		}
	}
}

void ABannonArenaBuilder::BuildStage(const FBannonArenaSpec& S)
{
	const FBannonStageSlot& St = S.Stage;
	if (!St.bEnabled) { StageFront = FVector(-(S.Ring.InsideRopesCm * 0.5f + 600.f), 0, 0); return; }
	const FVector D = St.DeckSizeCm;            // X = width across (laid along UE Y), Y = height, Z = depth (UE X)
	const float FrontX = -St.DistanceFromRingCm;
	StageFront = FVector(FrontX, 0, D.Y);
	const float CX = FrontX - D.Z * 0.5f;
	AddPiece(TEXT("StageDeck"), &St.Deck, BannonArenaShapes::Cube, FVector(CX, 0, D.Y * 0.5f), FVector(D.Z, D.X, D.Y), FRotator::ZeroRotator, S.Branding.Ramp);
	const float BackX = FrontX - D.Z;
	AddPiece(TEXT("StagePortal"), &St.EntrancePortal, BannonArenaShapes::Cube, FVector(FrontX - 30.f, 0, D.Y + 160.f), FVector(20.f, 300.f, 320.f), FRotator::ZeroRotator, S.Branding.Accent);
	for (int32 i = 0; i < St.Walls.Num(); ++i)
	{
		const float Side = (i % 2 == 0) ? 1.f : -1.f;
		AddPiece(TEXT("StageWall"), &St.Walls[i], BannonArenaShapes::Cube, FVector(BackX, Side * (D.X * 0.25f + (i / 2) * D.X * 0.25f), D.Y + 400.f), FVector(30.f, D.X * 0.25f, 800.f), FRotator::ZeroRotator, TEXT("#0a0a0e"));
	}
	AddPiece(TEXT("StageHeader"), &St.Header, BannonArenaShapes::Cube, FVector(BackX + 20.f, 0, D.Y + 1350.f), FVector(30.f, D.X, 120.f), FRotator::ZeroRotator, S.Branding.Accent);

	// titantron centred above the portal, facing the ring (+X)
	const FBannonTronSlot& T = S.Titantron;
	if (T.bEnabled)
	{
		const FVector TronC(BackX + 10.f, 0, D.Y + T.BottomHeightCm + T.ScreenSizeCm.Y * 0.5f);
		AddPiece(TEXT("TitantronFrame"), &T.Frame, BannonArenaShapes::Cube, TronC - FVector(15.f, 0, 0), FVector(20.f, T.ScreenSizeCm.X + 60.f, T.ScreenSizeCm.Y + 60.f), FRotator::ZeroRotator, TEXT("#0a0a0e"));
		AddPiece(TEXT("TitantronScreen"), &T.Screen, BannonArenaShapes::Plane, TronC, FVector(T.ScreenSizeCm.Y, T.ScreenSizeCm.X, 1.f), FRotator(-90.f, 0, 0), S.Branding.Tron);
	}
	const FBannonMiniTronSlot& M = S.MiniTrons;
	for (int32 i = 0; i < M.Count; ++i)
	{
		const float Side = (i % 2 == 0) ? 1.f : -1.f;
		const float Lat = M.LateralOffsetCm * (1 + i / 2);
		AddPiece(TEXT("MiniTron"), &M.Screen, BannonArenaShapes::Plane, FVector(BackX + 12.f, Side * Lat, D.Y + M.BottomHeightCm + M.ScreenSizeCm.Y * 0.5f),
			FVector(M.ScreenSizeCm.Y, M.ScreenSizeCm.X, 1.f), FRotator(-90.f, 0, 0), S.Branding.Tron);
	}
	if (M.bCenterHung)
	{
		const float F = M.CenterHungFaceCm.X;
		for (int32 k = 0; k < 4; ++k)
		{
			const float Yaw = 90.f * k;
			const FVector Dir = FRotator(0, Yaw, 0).Vector();
			AddPiece(TEXT("CenterHungFace"), &M.Screen, BannonArenaShapes::Plane, Dir * (F * 0.5f) + FVector(0, 0, M.CenterHungHeightCm),
				FVector(M.CenterHungFaceCm.Y, F, 1.f), FRotator(-90.f, Yaw, 0), S.Branding.Tron);
		}
	}
}

void ABannonArenaBuilder::BuildRamp(const FBannonArenaSpec& S)
{
	const FBannonRampSlot& R = S.Ramp;
	const float DeckHalf = S.Ring.InsideRopesCm * 0.5f + S.Ring.ApronWidthCm;
	const float EndX = -(DeckHalf + R.GapToApronCm);
	RampEnd = FVector(EndX, 0, R.HeightAtRingCm);
	if (!R.bEnabled || !S.Stage.bEnabled) { return; }
	const float StartX = StageFront.X;
	const float Len = FMath::Abs(EndX - StartX);
	const float Rise = R.HeightAtStageCm - R.HeightAtRingCm;
	const float PitchDeg = FMath::RadiansToDegrees(FMath::Atan2(Rise, Len));
	const FVector Mid((StartX + EndX) * 0.5f, 0, (R.HeightAtStageCm + R.HeightAtRingCm) * 0.5f - 10.f);
	AddPiece(TEXT("Ramp"), &R.Surface, BannonArenaShapes::Cube, Mid, FVector(Len, R.WidthCm, 20.f), FRotator(-PitchDeg, 0, 0), S.Branding.Ramp);
	if (R.LedEdges.bEnabled)
	{
		for (float Sy : { 1.f, -1.f })
		{
			FBannonArenaPart Led = R.LedEdges; if (Led.PrimaryColor.IsEmpty()) { Led.PrimaryColor = S.Branding.Accent; }
			AddPiece(TEXT("RampLed"), &Led, BannonArenaShapes::Cube, Mid + FVector(0, Sy * (R.WidthCm * 0.5f + 6.f), 0), FVector(Len, 12.f, 22.f), FRotator(-PitchDeg, 0, 0), S.Branding.Accent);
		}
	}
}

void ABannonArenaBuilder::BuildLighting(const FBannonArenaSpec& S)
{
	const FBannonLightingSlot& L = S.Lighting;
	const FVector RingC(0, 0, S.Ring.MatHeightCm);
	// ring: overhead key plus N-1 around the truss
	for (int32 i = 0; i < FMath::Max(1, L.Ring.Count); ++i)
	{
		const float A = (2.f * PI) * i / FMath::Max(1, L.Ring.Count);
		const FVector P = (i == 0) ? FVector(0, 0, L.Ring.HeightCm) : FVector(FMath::Cos(A) * 550.f, FMath::Sin(A) * 550.f, L.Ring.HeightCm);
		AddSpot(TEXT("RingLight"), L.Ring, P, RingC);
	}
	for (int32 i = 0; i < L.Ceiling.Count; ++i)
	{
		const float A = (2.f * PI) * i / FMath::Max(1, L.Ceiling.Count);
		AddSpot(TEXT("CeilingLight"), L.Ceiling, FVector(FMath::Cos(A) * 2000.f, FMath::Sin(A) * 2000.f, L.Ceiling.HeightCm), FVector(FMath::Cos(A) * 1600.f, FMath::Sin(A) * 1600.f, 0));
	}
	for (int32 i = 0; i < L.Stage.Count && S.Stage.bEnabled; ++i)
	{
		const float Y = (L.Stage.Count == 1) ? 0.f : FMath::Lerp(-500.f, 500.f, float(i) / (L.Stage.Count - 1));
		AddSpot(TEXT("StageLight"), L.Stage, FVector(StageFront.X + 600.f, Y, L.Stage.HeightCm), StageFront);
	}
	for (int32 i = 0; i < L.Rim.Count; ++i)
	{
		const float A = (2.f * PI) * (i + 0.5f) / FMath::Max(1, L.Rim.Count);
		AddSpot(TEXT("RimLight"), L.Rim, FVector(FMath::Cos(A) * 700.f, FMath::Sin(A) * 700.f, L.Rim.HeightCm), RingC + FVector(0, 0, 100.f));
	}
	if (L.bLightingTruss)
	{
		AddPiece(TEXT("TrussX"), nullptr, BannonArenaShapes::Cube, FVector(0, 0, L.Ring.HeightCm + 40.f), FVector(1500.f, 40.f, 40.f), FRotator::ZeroRotator, TEXT("#15161a"));
		AddPiece(TEXT("TrussY"), nullptr, BannonArenaShapes::Cube, FVector(0, 0, L.Ring.HeightCm + 40.f), FVector(40.f, 1500.f, 40.f), FRotator::ZeroRotator, TEXT("#15161a"));
	}
	// Visual Condition (hue/fog/contrast/saturation) is applied by the level's post-process volume and
	// exponential height fog; see docs/arenas/ARENA_CREATOR_DESIGN.md §Lighting.
}

void ABannonArenaBuilder::BuildSignage(const FBannonArenaSpec& S)
{
	const FBannonSignageSlot& G = S.Signage;
	if (!G.bRibbonBoards) { return; }
	// ribbon boards ring the bowl just above the first seating tier; placeholder = thin emissive band
	const float R = S.Ring.InsideRopesCm * 0.5f + S.Ringside.BarricadeDistanceFromRingCm + S.Crowd.FirstRowDistanceFromBarricadeCm + 900.f;
	for (int32 k = 0; k < 4; ++k)
	{
		const float Yaw = 90.f * k;
		const FVector Dir = FRotator(0, Yaw, 0).Vector();
		AddPiece(TEXT("RibbonBoard"), &G.Ribbon, BannonArenaShapes::Cube, Dir * R + FVector(0, 0, 450.f), FVector(10.f, R * 1.6f, G.RibbonHeightCm), FRotator(0, Yaw, 0), S.Branding.Accent);
	}
}

void ABannonArenaBuilder::BuildProps(const FBannonArenaSpec& S)
{
	const int32 N = FMath::Min(S.Props.Num(), 128);
	for (int32 i = 0; i < N; ++i)
	{
		const FBannonPropPlacement& P = S.Props[i];
		if (P.Mesh.IsNull()) { continue; }   // GLB-only props are imported first (tools/arenas/README)
		UStaticMeshComponent* C = NewObject<UStaticMeshComponent>(this, MakeUniqueObjectName(this, UStaticMeshComponent::StaticClass(), P.PropId));
		C->SetupAttachment(Root);
		C->SetStaticMesh(P.Mesh.LoadSynchronous());
		C->SetRelativeTransform(FTransform(FRotator(0, P.YawDeg, 0), P.LocationCm, FVector(P.Scale)));
		C->SetMobility(P.bPhysics ? EComponentMobility::Movable : EComponentMobility::Static);
		C->RegisterComponent();
		if (P.bPhysics) { C->SetSimulatePhysics(true); }
		Built.Add(C);
	}
}

// ── queries ────────────────────────────────────────────────────────────────────────────────────────

FVector ABannonArenaBuilder::GetStageFrontCm() const { return GetActorTransform().TransformPosition(StageFront); }
FVector ABannonArenaBuilder::GetRampEndCm() const    { return GetActorTransform().TransformPosition(RampEnd); }

FBox ABannonArenaBuilder::GetRingBoundsCm() const
{
	const FBannonArenaSpec* S = ActiveSpec();
	if (!S) { return FBox(ForceInit); }
	const float H = S->Ring.InsideRopesCm * 0.5f;
	const float Top = S->Ring.MatHeightCm + (S->Ring.RopeHeightsCm.Num() ? S->Ring.RopeHeightsCm.Last() : S->Ring.FenceHeightCm);
	return FBox(FVector(-H, -H, S->Ring.MatHeightCm), FVector(H, H, Top)).TransformBy(GetActorTransform());
}

void ABannonArenaBuilder::ApplyToArenaActor(AActor* ArenaActor) const
{
	const FBannonArenaSpec* S = ActiveSpec();
	if (!S || !ArenaActor) { return; }
	// ABannonArena lives in BannonCore (which depends on this module, not the reverse), so set its
	// RingHalfExtent by reflection instead of including its header.
	if (FFloatProperty* P = FindFProperty<FFloatProperty>(ArenaActor->GetClass(), TEXT("RingHalfExtent")))
	{
		P->SetPropertyValue_InContainer(ArenaActor, S->Ring.InsideRopesCm * 0.5f);
	}
}
