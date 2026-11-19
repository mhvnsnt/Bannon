// Copyright BANNON.
#include "Arena/BannonArenaDefinition.h"

const FPrimaryAssetType UBannonArenaDefinition::AssetType(TEXT("BannonArena"));

FPrimaryAssetId UBannonArenaDefinition::GetPrimaryAssetId() const
{
	const FName Id = Spec.ArenaId.IsNone() ? GetFName() : Spec.ArenaId;
	return FPrimaryAssetId(AssetType, Id);
}

FLinearColor UBannonArenaDefinition::ToLinear(const FString& Hex)
{
	FString H = Hex.TrimStartAndEnd();
	H.RemoveFromStart(TEXT("#"));
	H.RemoveFromStart(TEXT("0x"));
	if (H.Len() != 6 && H.Len() != 8) { return FLinearColor(1.f, 0.f, 1.f, 1.f); }
	return FLinearColor(FColor::FromHex(H));   // FColor is sRGB; FLinearColor(FColor) decodes it
}

TArray<FString> UBannonArenaDefinition::Validate() const
{
	TArray<FString> W;
	const FBannonRingSlot& R = Spec.Ring;
	if (R.Shape != EBannonRingShape::None)
	{
		// 14–20ft for roped rings; an octagon cage is measured across (UFC: 30ft) so allow up to 30ft.
		const float MaxCm = (R.Shape == EBannonRingShape::Octagon) ? 914.4f + 1.f : 609.6f + 1.f;
		if (R.InsideRopesCm < 426.7f || R.InsideRopesCm > MaxCm)
		{
			W.Add(FString::Printf(TEXT("ring: InsideRopesCm %.1f outside real range 426.7–%.1f"), R.InsideRopesCm, MaxCm));
		}
		if (R.MatHeightCm < 60.f || R.MatHeightCm > 125.f)
		{
			W.Add(FString::Printf(TEXT("ring: MatHeightCm %.1f outside 60–125"), R.MatHeightCm));
		}
		for (int32 i = 1; i < R.RopeHeightsCm.Num(); ++i)
		{
			if (R.RopeHeightsCm[i] <= R.RopeHeightsCm[i - 1]) { W.Add(TEXT("ring: rope heights must ascend bottom→top")); break; }
		}
		if (R.RopeHeightsCm.Num() > 0 && R.PostHeightAboveMatCm < R.RopeHeightsCm.Last())
		{
			W.Add(TEXT("ring: post shorter than the top rope"));
		}
	}
	const FBannonRingsideSlot& S = Spec.Ringside;
	if (S.BarricadeStyle != EBannonBarricadeStyle::None && S.BarricadeStyle != EBannonBarricadeStyle::Rope)
	{
		if (S.BarricadeDistanceFromRingCm < 182.9f) { W.Add(TEXT("ringside: barricade closer than 6ft to the ring")); }
		if (S.BarricadeHeightCm < 106.7f)            { W.Add(TEXT("ringside: barricade lower than 42in")); }
	}
	if (Spec.Props.Num() > 128) { W.Add(FString::Printf(TEXT("props: %d placed, 128 prop points max"), Spec.Props.Num())); }
	if (Spec.Ramp.bEnabled && !Spec.Stage.bEnabled) { W.Add(TEXT("ramp enabled without a stage")); }
	return W;
}
