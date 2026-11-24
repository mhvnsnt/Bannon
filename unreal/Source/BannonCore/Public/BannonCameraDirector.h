// Copyright BANNON.
// UBannonCameraDirector — picks which camera view the player sees, and moves
// the camera there. It does not replace the existing camera pieces; it
// DIRECTS them:
//   * ABannonCameraCraneController — the bezier crane (stage-to-ring moves).
//   * UBannonDirectorCamera — midpoint tracking + the impact punch-in.
//   * UBannonDynamicCamera — framing maths (where the camera stands so both
//     fighters are in frame).
// The director owns the MODE (broadcast / entrance / replay / ramp-facing /
// third-person — 2K's gameplay camera options) and the per-phase entrance
// shots, and hands the other pieces their cues. The Lyra camera-mode stack
// (penetration avoidance etc.) sits underneath, per the integration matrix
// (Camera = ADAPT: Lyra's stack + Bannon's broadcast/entrance director).
//
// 2K REFERENCES:
//   * Gameplay camera options: Standard, Ramp-Facing, Third-Person; 2K25
//     added a player-controlled third-person camera that works during
//     entrances; 2K26 added user-defined entrance camera angles.
//     https://wwe.2k.com/2k25/ringside-report/gameplay/
//     https://www.gamesradar.com/games/wwe-2k/wwe-2k26-preview/
//   * Bannon's web broadcast already has a per-phase shot list (STAGE wide
//     from the ring, RAMP tracking, APRON from inside the ring, RING low
//     hero) — the director carries the same shots into UE.
//     docs/evidence/entrance_sequence_2026-11-19/RESEARCH_2K_ENTRANCE_FLOW.md
//
// HOW IT IS WIRED: attach this component to the GameMode (or a camera rig
// actor), bind a camera actor with BindCameraActor, and point the player
// controller at that camera actor (SetViewTargetWithBlend — the level BP's
// job, not this component's). The director moves the bound camera actor
// every tick from the current mode. On mobile the Broadcast mode is the
// default: one fixed hard-cam, no per-frame allocation, cheapest to render.
//
// S5 — CLOSE-UPS + OFF-SCREEN SWAPS: TriggerCloseUp frames a subject tight
// for a few seconds (the Ghoul finisher's cinematic close camera on the
// VICTIM — the level Blueprint binds the Ghoul meter's OnGhoulFinisher to
// it). BeginOffScreenSwap / EndOffScreenSwap bracket a prop swap the player
// must not see (a pre-match set piece spawning during a camera cut): while
// the swap is active the camera HOLDS — no framing updates that would reveal
// the spawn. The swap window is a general director service any finisher or
// set piece can use, not a Ghoul-only trick.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonEntranceAsset.h"
#include "BannonCameraDirector.generated.h"

class ABannonCameraCraneController;
class UBannonDirectorCamera;
class UBannonDynamicCamera;
class ACameraActor;

/** Which view the player sees (2K's gameplay camera options + Replay). */
UENUM(BlueprintType)
enum class EBannonCameraMode : uint8
{
	/** 2K Standard: the fixed hard-cam on the side of the ring. */
	Broadcast,
	/** Directed per-phase shots while a wrestler walks out. */
	Entrance,
	/** Slow-motion orbit after a big move. */
	Replay,
	/** 2K's Ramp-Facing option: shot from the entrance side. */
	RampFacing,
	/** 2K25's player-controlled third-person camera. */
	ThirdPerson
};

/** One directed entrance shot: where the camera stands for a beat. */
USTRUCT(BlueprintType)
struct FEntranceCameraShot
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	EBannonEntrancePhase Phase = EBannonEntrancePhase::Stage;

	/** Shot name for the editor ("stage_wide", "ramp_tracking"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	FName ShotName;

	/** Camera position relative to the wrestler (cm). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	FVector CameraOffset = FVector(-1200.0f, 0.0f, 300.0f);

	/** What the camera looks at, relative to the wrestler (cm). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	FVector LookAtOffset = FVector(0.0f, 0.0f, 140.0f);

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	float FOV = 55.0f;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonCameraModeChanged, EBannonCameraMode, NewMode);

UCLASS(ClassGroup=(BannonCamera), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonCameraDirector : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonCameraDirector();

	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

	/** The camera actor this director moves. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void BindCameraActor(ACameraActor* CameraActor);

	/** The crane actor (bezier stage-to-ring moves). Auto-found in
	 * BeginPlay when not bound. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void BindCraneController(ABannonCameraCraneController* Crane);

	/** Switch views. Entrance mode needs SetEntranceSubject first. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void SetCameraMode(EBannonCameraMode NewMode);

	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	EBannonCameraMode GetCameraMode() const { return CurrentMode; }

	/** The wrestler the entrance shots follow. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void SetEntranceSubject(AActor* Subject);

	/** Tell the director which entrance beat is playing (the entrance
	 * system calls this on every phase change). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void SetEntrancePhase(EBannonEntrancePhase Phase);

	/** The shot for one beat (the 2K/web per-phase list, editable). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	FEntranceCameraShot GetEntranceShot(EBannonEntrancePhase Phase) const;

	/** The fighters the broadcast camera frames (usually two). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void SetFramingTargets(const TArray<AActor*>& Targets);

	/** Punch the camera in on a big hit (delegates to the director
	 * camera component when one is on the owner). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void TriggerImpactPunchIn(float ImpactForce);

	/** Start a replay: slow motion + an orbit around the target. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void StartReplay(AActor* Target, float Duration = 3.0f, float TimeDilation = 0.3f);

	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void EndReplay();

	/** Frame a subject tight for a few seconds, then return to the broadcast view.
	 * The Ghoul finisher's cinematic close camera (on the VICTIM — the level
	 * Blueprint binds the Ghoul meter's OnGhoulFinisher to this, passing the
	 * victim). Overrides the current mode while it runs; it does not change the mode. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void TriggerCloseUp(AActor* Subject, float Duration = 2.5f);

	/** Open an off-screen swap window: while it is active the camera HOLDS (no
	 * framing updates), so a prop swap — a pre-match set piece spawning, a table
	 * being placed — happens without the player watching it pop in. The caller
	 * owns the cut (a hard cut to a crowd shot, or a camera move away); this is
	 * the director's half: the camera does not move while the swap runs. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void BeginOffScreenSwap();

	/** Close the swap window (the camera resumes framing). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Camera")
	void EndOffScreenSwap();

	UFUNCTION(BlueprintPure, Category="Bannon|Camera")
	bool IsOffScreenSwapActive() const { return bOffScreenSwapActive; }

	/** Fired when the mode changes (the UI listens for it). */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Camera")
	FBannonCameraModeChanged OnCameraModeChanged;

	/** The per-phase entrance shots (2K/web list, editable in the editor). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	TArray<FEntranceCameraShot> EntranceShots;

	/** Base field of view for the broadcast camera. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	float BroadcastFOV = 50.0f;

	/** How fast the camera eases to a new shot (higher = snappier). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Camera")
	float ShotBlendSpeed = 4.0f;

protected:
	/** The crane's stage-to-ring bezier move, fired when the entrance
	 * reaches the Ring-In beat. */
	void FireCraneTransition();

private:
	void UpdateBroadcastCamera(float DeltaTime);
	void UpdateEntranceCamera(float DeltaTime);
	void UpdateReplayCamera(float DeltaTime);
	void UpdateThirdPersonCamera(float DeltaTime);
	void UpdateCloseUpCamera(float DeltaTime);
	void ApplyCameraTransform(const FVector& Location, const FRotator& Rotation, float FOV);

	UPROPERTY()
	TObjectPtr<ACameraActor> BoundCamera;

	UPROPERTY()
	TObjectPtr<ABannonCameraCraneController> CraneController;

	UPROPERTY()
	TObjectPtr<UBannonDirectorCamera> DirectorCamera;

	UPROPERTY()
	TObjectPtr<UBannonDynamicCamera> DynamicCamera;

	UPROPERTY()
	TObjectPtr<AActor> EntranceSubject;

	TArray<TWeakObjectPtr<AActor>> FramingTargets;
	TWeakObjectPtr<AActor> ReplayTarget;

	// S5: the close-up override (a timed tight frame that does not change the mode)
	// and the off-screen swap window (the camera holds while a swap runs).
	TWeakObjectPtr<AActor> CloseUpTarget;
	float CloseUpTimeLeft = 0.0f;
	bool bOffScreenSwapActive = false;

	EBannonCameraMode CurrentMode = EBannonCameraMode::Broadcast;
	EBannonEntrancePhase CurrentEntrancePhase = EBannonEntrancePhase::Stage;
	float ReplayTimeLeft = 0.0f;
	float ReplayOrbitAngle = 0.0f;
	float ReplayTimeDilation = 0.3f;
	FVector SmoothedLocation = FVector::ZeroVector;
	FRotator SmoothedRotation = FRotator::ZeroRotator;
	float SmoothedFOV = 50.0f;
	bool bHasSmoothed = false;
};
