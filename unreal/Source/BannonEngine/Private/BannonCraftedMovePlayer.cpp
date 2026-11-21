// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonCraftedMovePlayer.h"
#include "Components/SkeletalMeshComponent.h"
#include "Animation/AnimInstance.h"

UBannonCraftedMovePlayer::UBannonCraftedMovePlayer()
{
	PrimaryComponentTick.bCanEverTick = false;
}

void UBannonCraftedMovePlayer::BeginPlay()
{
	Super::BeginPlay();
}

void UBannonCraftedMovePlayer::EndPlay(const EEndPlayReason::Type EndPlayReason)
{
	StopCraftedMove();
	Super::EndPlay(EndPlayReason);
}

bool UBannonCraftedMovePlayer::PlayCraftedMove(const FCraftedMove& Move)
{
	if (Move.Parts.Num() == 0)
	{
		UE_LOG(LogTemp, Warning, TEXT("PlayCraftedMove %s: no parts to play"), *Move.MoveID.ToString());
		return false;
	}
	if (bPlaying) StopCraftedMove();
	PlayingMove = Move;
	CurrentMoveID = Move.MoveID;
	bPlaying = true;
	PlayPart(0);
	return true;
}

void UBannonCraftedMovePlayer::StopCraftedMove()
{
	if (!bPlaying) return;
	bPlaying = false;
	if (UWorld* World = GetWorld())
	{
		World->GetTimerManager().ClearTimer(PartTimerHandle);
		World->GetTimerManager().ClearTimer(ImpactTimerHandle);
	}
	// Stop any montage still playing on the owner.
	if (AActor* Owner = GetOwner())
	{
		if (USkeletalMeshComponent* Mesh = Owner->FindComponentByClass<USkeletalMeshComponent>())
		{
			if (UAnimInstance* Anim = Mesh->GetAnimInstance())
			{
				Anim->StopAllMontages(0.1f);
			}
		}
	}
	OnCraftedMoveFinished.Broadcast(CurrentMoveID, false);
	CurrentPartIndex = -1;
	CurrentMoveID = NAME_None;
}

void UBannonCraftedMovePlayer::PlayPart(int32 Index)
{
	if (!bPlaying || !PlayingMove.Parts.IsValidIndex(Index)) return;
	CurrentPartIndex = Index;
	const FMoveCraftPart& Part = PlayingMove.Parts[Index];
	OnCraftedMovePartStarted.Broadcast(Index, Part.PartID);

	// The montage, when one is assigned. Parts ship without montages until
	// the animation is authored — a part with no montage is a timed beat.
	if (!Part.PartMontage.IsNull())
	{
		if (AActor* Owner = GetOwner())
		{
			if (USkeletalMeshComponent* Mesh = Owner->FindComponentByClass<USkeletalMeshComponent>())
			{
				if (UAnimInstance* Anim = Mesh->GetAnimInstance())
				{
					if (UAnimMontage* Montage = Part.PartMontage.LoadSynchronous())
					{
						Anim->Montage_Play(Montage);
					}
				}
			}
		}
	}
	UWorld* World = GetWorld();
	if (!World) return;
	// The impact: the damage lands at HitTimeSec inside the part.
	if (Part.bIsImpact)
	{
		FTimerDelegate ImpactDelegate;
		ImpactDelegate.BindUObject(this, &UBannonCraftedMovePlayer::FireImpact, Index);
		World->GetTimerManager().SetTimer(ImpactTimerHandle, ImpactDelegate, FMath::Max(0.0f, Part.HitTimeSec), false);
	}
	// The next part (or the finish) at the end of this part's duration.
	FTimerDelegate NextDelegate;
	NextDelegate.BindUObject(this, &UBannonCraftedMovePlayer::AdvanceToNextPart);
	World->GetTimerManager().SetTimer(PartTimerHandle, NextDelegate, FMath::Max(0.05f, Part.DurationSec), false);
}

void UBannonCraftedMovePlayer::FireImpact(int32 PartIndex)
{
	if (!bPlaying || !PlayingMove.Parts.IsValidIndex(PartIndex)) return;
	OnCraftedMoveImpact.Broadcast(PartIndex, PlayingMove.Parts[PartIndex].DamageSharePct);
}

void UBannonCraftedMovePlayer::AdvanceToNextPart()
{
	if (!bPlaying) return;
	const int32 Next = CurrentPartIndex + 1;
	if (PlayingMove.Parts.IsValidIndex(Next))
	{
		PlayPart(Next);
		return;
	}
	// The move is done.
	const FName FinishedID = CurrentMoveID;
	bPlaying = false;
	CurrentPartIndex = -1;
	CurrentMoveID = NAME_None;
	OnCraftedMoveFinished.Broadcast(FinishedID, true);
}
