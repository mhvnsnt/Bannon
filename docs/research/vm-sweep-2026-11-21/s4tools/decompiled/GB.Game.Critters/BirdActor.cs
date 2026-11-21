using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.FSM.Bird;
using UnityEngine;

namespace GB.Game.Critters;

[Cpp2IlInjected.Token(Token = "0x2000630")]
public class BirdActor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000631")]
	public enum CollisionType
	{
		[Cpp2IlInjected.Token(Token = "0x4002078")]
		Enter,
		[Cpp2IlInjected.Token(Token = "0x4002079")]
		Stay,
		[Cpp2IlInjected.Token(Token = "0x400207A")]
		Exit
	}

	[Cpp2IlInjected.Token(Token = "0x2000632")]
	public enum TweetType
	{
		[Cpp2IlInjected.Token(Token = "0x400207C")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x400207D")]
		Angry
	}

	[Cpp2IlInjected.Token(Token = "0x4002024")]
	public static float ROUTE_RECALC_TIME;

	[Cpp2IlInjected.Token(Token = "0x4002025")]
	public static float STOP_CARRY_TIME;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002026")]
	[Header("Status")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002027")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002028")]
	public float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002029")]
	public bool birdActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400202A")]
	[Header("Routes")]
	public float IdleRouteCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400202B")]
	public float WanderRouteCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400202C")]
	public float AttackRouteCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400202D")]
	public float CarryRouteCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400202E")]
	[Header("State Times")]
	public float IdleTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400202F")]
	public float WanderTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002030")]
	public float MinWanderTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4002031")]
	public float MaxWanderTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002032")]
	public float MaxPerchTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002033")]
	public float MinPerchTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002034")]
	public float MaxPerchActionTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4002035")]
	public float MinPerchActionTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002036")]
	[Header("Physics")]
	public float movementForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4002037")]
	public float actorAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002038")]
	public float envAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4002039")]
	public float ActorCarryForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400203A")]
	public float SceneCarryForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x400203B")]
	public float maxVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400203C")]
	public float maxEnvAttackVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x400203D")]
	public float maxActorAttackVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400203E")]
	public float upForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x400203F")]
	public float environmentDropHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002040")]
	public float environmentDropRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4002041")]
	public float distanceForceIncreaseThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4002042")]
	public float ThrowStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4002043")]
	public float maxAttackVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002044")]
	[Header("Targeting")]
	public float fleeDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4002045")]
	public float reviveSearchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002046")]
	public float directFlightDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4002047")]
	[Header("Anger Modifiers")]
	public float UnconciousAnger;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002048")]
	public float FleeAnger;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002049")]
	public List<MovementNode> activeMovementNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400204A")]
	public MovementNode dropNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400204B")]
	public MovementNode idleNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400204C")]
	public int nodesIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x400204D")]
	[Header("Audio")]
	public GeneralAudioData idleTweetAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x400204E")]
	public GeneralAudioData angryTweetAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x400204F")]
	public GeneralAudioData knockoutAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4002050")]
	public GeneralAudioData birdFlappingAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4002051")]
	public float minTimeBetweenIdleTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4002052")]
	public float maxTimeBetweenIdleTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4002053")]
	public float minTimeBetweenAngryTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4002054")]
	public float maxTimeBetweenAngryTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4002055")]
	[SerializeField]
	private ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002056")]
	[SerializeField]
	public Rigidbody body;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002057")]
	[SerializeField]
	public Rigidbody leftWing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4002058")]
	[SerializeField]
	public Rigidbody rightWing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4002059")]
	[SerializeField]
	public Rigidbody tail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x400205A")]
	[SerializeField]
	public Rigidbody beak;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x400205B")]
	private float flapTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x12C")]
	[Cpp2IlInjected.Token(Token = "0x400205C")]
	private bool flap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x400205D")]
	public Rigidbody targetPart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x400205E")]
	public GameObject critterTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x400205F")]
	public Actor targetActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4002060")]
	public GameObject GrabbedItem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4002061")]
	private bool setup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4002062")]
	private SkinnedMeshRenderer skinnedMeshRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4002063")]
	private float blinkTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x164")]
	[Cpp2IlInjected.Token(Token = "0x4002064")]
	private float mouthTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4002065")]
	private int tweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x16C")]
	[Cpp2IlInjected.Token(Token = "0x4002066")]
	private float timeBetweenTweets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4002067")]
	private float triggerDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x174")]
	[Cpp2IlInjected.Token(Token = "0x4002068")]
	private float flapDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4002069")]
	private float distanceToTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x17C")]
	[Cpp2IlInjected.Token(Token = "0x400206A")]
	public float distanceSinceLastUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x400206B")]
	public float currentAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x184")]
	[Cpp2IlInjected.Token(Token = "0x400206C")]
	public Vector3 positionatLastUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
	[Cpp2IlInjected.Token(Token = "0x400206D")]
	private float LocalAnger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x194")]
	[Cpp2IlInjected.Token(Token = "0x400206E")]
	public float TimeSinceLastNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
	[Cpp2IlInjected.Token(Token = "0x400206F")]
	public float CheckForAgressionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4002070")]
	private InteractableObject interactableObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A8")]
	[Cpp2IlInjected.Token(Token = "0x4002071")]
	private BirdFSM birdMachine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B0")]
	[Cpp2IlInjected.Token(Token = "0x4002072")]
	private BirdNetworker birdNetworker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B8")]
	[Cpp2IlInjected.Token(Token = "0x4002073")]
	public CritterEscalationManager _BirdManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C0")]
	[Cpp2IlInjected.Token(Token = "0x4002074")]
	private TweetType currentTweetType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C4")]
	[Cpp2IlInjected.Token(Token = "0x4002075")]
	private bool waitingToThrow;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C8")]
	[Cpp2IlInjected.Token(Token = "0x4002076")]
	private Rigidbody throwRB;

	[Cpp2IlInjected.Token(Token = "0x60025B7")]
	[Cpp2IlInjected.Address(RVA = "0x5EF4D0", Offset = "0x5EE4D0", VA = "0x1805EF4D0")]
	public void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025B8")]
	[Cpp2IlInjected.Address(RVA = "0x5F0040", Offset = "0x5EF040", VA = "0x1805F0040")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025B9")]
	[Cpp2IlInjected.Address(RVA = "0x5F0FE0", Offset = "0x5EFFE0", VA = "0x1805F0FE0")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BA")]
	[Cpp2IlInjected.Address(RVA = "0x5F1150", Offset = "0x5F0150", VA = "0x1805F1150")]
	private void BirdMachine_onStateChange(int stateID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BB")]
	[Cpp2IlInjected.Address(RVA = "0x5F1290", Offset = "0x5F0290", VA = "0x1805F1290")]
	public void SetupStartDelay(float StartDelay = 0f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BC")]
	[Cpp2IlInjected.Address(RVA = "0x5F1350", Offset = "0x5F0350", VA = "0x1805F1350")]
	private void StartBird()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BD")]
	[Cpp2IlInjected.Address(RVA = "0x5F1150", Offset = "0x5F0150", VA = "0x1805F1150")]
	public void UpdateNetworkState(int newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BE")]
	[Cpp2IlInjected.Address(RVA = "0x5F1390", Offset = "0x5F0390", VA = "0x1805F1390")]
	public void SetClientState(BirdFSM.BirdStateID state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025BF")]
	[Cpp2IlInjected.Address(RVA = "0x5F1470", Offset = "0x5F0470", VA = "0x1805F1470")]
	public void SetBirdActive(bool activeState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C0")]
	[Cpp2IlInjected.Address(RVA = "0x5F14D0", Offset = "0x5F04D0", VA = "0x1805F14D0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C1")]
	[Cpp2IlInjected.Address(RVA = "0x5F1B90", Offset = "0x5F0B90", VA = "0x1805F1B90")]
	public void CheckToGoAggressive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C2")]
	[Cpp2IlInjected.Address(RVA = "0x5F1F10", Offset = "0x5F0F10", VA = "0x1805F1F10")]
	public void BlinkCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C3")]
	[Cpp2IlInjected.Address(RVA = "0x5F2080", Offset = "0x5F1080", VA = "0x1805F2080")]
	private void BlinkClose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C4")]
	[Cpp2IlInjected.Address(RVA = "0x5F2130", Offset = "0x5F1130", VA = "0x1805F2130")]
	private void BlinkOpen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C5")]
	[Cpp2IlInjected.Address(RVA = "0x5F21A0", Offset = "0x5F11A0", VA = "0x1805F21A0")]
	public void SetTarget(InteractableObjectData newTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C6")]
	[Cpp2IlInjected.Address(RVA = "0x5F2310", Offset = "0x5F1310", VA = "0x1805F2310")]
	public void SetTarget(Actor newTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C7")]
	[Cpp2IlInjected.Address(RVA = "0x5F24E0", Offset = "0x5F14E0", VA = "0x1805F24E0")]
	public void StopAttackingTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C8")]
	[Cpp2IlInjected.Address(RVA = "0x5F26E0", Offset = "0x5F16E0", VA = "0x1805F26E0")]
	public void RouteCheck(CritterEscalationManager.RouteType routeType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025C9")]
	[Cpp2IlInjected.Address(RVA = "0x5F2DC0", Offset = "0x5F1DC0", VA = "0x1805F2DC0")]
	private void NewIdleSpotRouteCheck(MovementNode lastIdleNode, int currentChecks, int maxChecks)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CA")]
	[Cpp2IlInjected.Address(RVA = "0x5F2F70", Offset = "0x5F1F70", VA = "0x1805F2F70")]
	public void ResetTweetTime()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CB")]
	[Cpp2IlInjected.Address(RVA = "0x5F2F80", Offset = "0x5F1F80", VA = "0x1805F2F80")]
	public void Tweet(TweetType tweetType, bool skipWait = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CC")]
	[Cpp2IlInjected.Address(RVA = "0x5F35B0", Offset = "0x5F25B0", VA = "0x1805F35B0")]
	public void MoveTowardPosition(Vector3 targetPos, float movementForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CD")]
	[Cpp2IlInjected.Address(RVA = "0x5F3A60", Offset = "0x5F2A60", VA = "0x1805F3A60")]
	public void JointBroken()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CE")]
	[Cpp2IlInjected.Address(RVA = "0x5F4040", Offset = "0x5F3040", VA = "0x1805F4040")]
	public void ResetJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025CF")]
	[Cpp2IlInjected.Address(RVA = "0x5F4160", Offset = "0x5F3160", VA = "0x1805F4160")]
	public void BreakJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D0")]
	[Cpp2IlInjected.Address(RVA = "0x5F4300", Offset = "0x5F3300", VA = "0x1805F4300")]
	public void ThrowObject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D1")]
	[Cpp2IlInjected.Address(RVA = "0x5F4390", Offset = "0x5F3390", VA = "0x1805F4390")]
	public void ChangePartGravity(bool useGravity)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D2")]
	[Cpp2IlInjected.Address(RVA = "0x5F4510", Offset = "0x5F3510", VA = "0x1805F4510")]
	public void CheckHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D3")]
	[Cpp2IlInjected.Address(RVA = "0x5F47A0", Offset = "0x5F37A0", VA = "0x1805F47A0")]
	private void RegenHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D4")]
	[Cpp2IlInjected.Address(RVA = "0x3B5270", Offset = "0x3B4270", VA = "0x1803B5270")]
	public void SetHealth(float newHealth)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D5")]
	[Cpp2IlInjected.Address(RVA = "0x5F4850", Offset = "0x5F3850", VA = "0x1805F4850")]
	public void SetDamageModifier(InteractableObject.Damage damageModifier)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D6")]
	[Cpp2IlInjected.Address(RVA = "0x5F4880", Offset = "0x5F3880", VA = "0x1805F4880")]
	public void FlapWings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025D7")]
	[Cpp2IlInjected.Address(RVA = "0x5F4E60", Offset = "0x5F3E60", VA = "0x1805F4E60")]
	public bool FindTargetEnvironment()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025D8")]
	[Cpp2IlInjected.Address(RVA = "0x5F5020", Offset = "0x5F4020", VA = "0x1805F5020")]
	public bool FindTargetActor()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025D9")]
	[Cpp2IlInjected.Address(RVA = "0x5F5090", Offset = "0x5F4090", VA = "0x1805F5090")]
	public bool FindDropTarget()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025DA")]
	[Cpp2IlInjected.Address(RVA = "0x5F5100", Offset = "0x5F4100", VA = "0x1805F5100")]
	public void SetupGrab(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025DB")]
	[Cpp2IlInjected.Address(RVA = "0x5F57F0", Offset = "0x5F47F0", VA = "0x1805F57F0")]
	public void CheckAndSetupGrab(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025DC")]
	[Cpp2IlInjected.Address(RVA = "0x5F5920", Offset = "0x5F4920", VA = "0x1805F5920")]
	public BirdFSM.BirdStateID GetCurrentState()
	{
		return default(BirdFSM.BirdStateID);
	}

	[Cpp2IlInjected.Token(Token = "0x60025DD")]
	[Cpp2IlInjected.Address(RVA = "0x5F5940", Offset = "0x5F4940", VA = "0x1805F5940")]
	public void CheckDamage(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025DE")]
	[Cpp2IlInjected.Address(RVA = "0x5F5950", Offset = "0x5F4950", VA = "0x1805F5950")]
	private void CheckDamage_impl(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025DF")]
	[Cpp2IlInjected.Address(RVA = "0x5F5DC0", Offset = "0x5F4DC0", VA = "0x1805F5DC0")]
	public bool ShouldFlyAway()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025E0")]
	[Cpp2IlInjected.Address(RVA = "0x5F6220", Offset = "0x5F5220", VA = "0x1805F6220")]
	public void PeckAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E1")]
	[Cpp2IlInjected.Address(RVA = "0x5F66B0", Offset = "0x5F56B0", VA = "0x1805F66B0")]
	public void HopAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E2")]
	[Cpp2IlInjected.Address(RVA = "0x5F6CF0", Offset = "0x5F5CF0", VA = "0x1805F6CF0")]
	public void LeftWingAddTorque(float torque)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E3")]
	[Cpp2IlInjected.Address(RVA = "0x5F6E30", Offset = "0x5F5E30", VA = "0x1805F6E30")]
	public void RightWingAddTorque(float torque)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E4")]
	[Cpp2IlInjected.Address(RVA = "0x5F6F80", Offset = "0x5F5F80", VA = "0x1805F6F80")]
	public void AlignBodyToUpVector(Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E5")]
	[Cpp2IlInjected.Address(RVA = "0x5F6FF0", Offset = "0x5F5FF0", VA = "0x1805F6FF0")]
	public void AlignBodyForwardVector(Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E6")]
	[Cpp2IlInjected.Address(RVA = "0x5F7100", Offset = "0x5F6100", VA = "0x1805F7100")]
	public void AlignBodyUpVector(Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E7")]
	[Cpp2IlInjected.Address(RVA = "0x5F7210", Offset = "0x5F6210", VA = "0x1805F7210")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025E8")]
	[Cpp2IlInjected.Address(RVA = "0x5F74E0", Offset = "0x5F64E0", VA = "0x1805F74E0")]
	public BirdActor()
	{
	}
}
