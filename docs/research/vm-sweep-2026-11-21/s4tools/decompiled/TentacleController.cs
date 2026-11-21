using System.Collections.Generic;
using System.ComponentModel;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200020E")]
public class TentacleController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000925")]
	public TentacleSegment[] segments;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000926")]
	public TentacleSegment RootSegment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000927")]
	public TentacleSegment TipSegment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000928")]
	[Header("Physics Settings")]
	public float idleForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000929")]
	public float attackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400092A")]
	public float retreteForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400092B")]
	public float upForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400092C")]
	public float shrugForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400092D")]
	public float maxVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400092E")]
	public float maxAngularVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400092F")]
	public Collider splashAudioCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000930")]
	[Header("Move Position Speed")]
	public float IdlePosMoveFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000931")]
	public float AttackPosMoveFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000932")]
	public float RetreatPosMoveFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000933")]
	public float FlailPosMoveFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000934")]
	public float MoveFactorVariation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000935")]
	[Header("Targeting Settings")]
	public Transform searchArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000936")]
	public float searchRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000937")]
	public Rigidbody targetedTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000938")]
	public Vector3 enviromentTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000939")]
	[Header("Flail Target Settings")]
	public Vector3 flailTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400093A")]
	public Transform flailTargetSearchCenter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400093B")]
	public float flailRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x400093C")]
	public bool drawFlailTargetArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400093D")]
	public LayerMask FlailTargetLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x400093E")]
	public float flailInterestTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400093F")]
	private float flailInterestTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4000940")]
	[Header("Position Settings")]
	public Vector3 disabledPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000941")]
	public Vector3 idlePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000942")]
	public Vector3 attackPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000943")]
	public Vector3 retretePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4000944")]
	public float MoveThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000945")]
	[Header("Grab Settings")]
	public LayerMask ActorTargettingLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4000946")]
	public LayerMask EnvironmentTargetingLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4000947")]
	public float playerGripStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x4000948")]
	public float environmentGripStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4000949")]
	public float releaseHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x400094A")]
	public float throwHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400094B")]
	public float minGrabHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10C")]
	[Cpp2IlInjected.Token(Token = "0x400094C")]
	public float ForceReleaseTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x400094D")]
	public float DragReleaseChanceTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x400094E")]
	public float FlailReleaseChanceTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400094F")]
	public float ReleaseTimerVariance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11C")]
	[Cpp2IlInjected.Token(Token = "0x4000950")]
	public float throwStrengthMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4000951")]
	private float releaseTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x4000952")]
	private float objectHeldTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4000953")]
	[HideInInspector]
	public bool hasObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x129")]
	[Cpp2IlInjected.Token(Token = "0x4000954")]
	[HideInInspector]
	public bool objectIsActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4000955")]
	public GeneralAudioData grabAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4000956")]
	[Header("Aggression Settings")]
	public float idleTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x13C")]
	[Cpp2IlInjected.Token(Token = "0x4000957")]
	public float attackTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4000958")]
	public float flailTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x144")]
	[Cpp2IlInjected.Token(Token = "0x4000959")]
	public float retreatingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x400095A")]
	public float dragToDepthsTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x400095B")]
	[Range(0f, 100f)]
	public float targetedAttackChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x400095C")]
	public float InterestTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x154")]
	[Cpp2IlInjected.Token(Token = "0x400095D")]
	[Description("Kill (retreating in the depths) is tied to aggression this is added to the range to give a chance of leaving the player alone")]
	public float forgivePlayerChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x400095E")]
	public float releaseTargetChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x15C")]
	[Cpp2IlInjected.Token(Token = "0x400095F")]
	[Header("Idle")]
	[Header("Tranistion Chance Settings")]
	public float IdleToFlail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4000960")]
	[Header("Attack Target")]
	public float TargetToFlail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x164")]
	[Cpp2IlInjected.Token(Token = "0x4000961")]
	[Header("Attack Environment")]
	public float EnvToFlail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4000962")]
	[Header("Flail")]
	public float FlailToFlail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x16C")]
	[Cpp2IlInjected.Token(Token = "0x4000963")]
	[Header("Status")]
	public TentacleControllerState state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4000964")]
	public TentacleControllerState lastState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x174")]
	[Cpp2IlInjected.Token(Token = "0x4000965")]
	public float stateTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4000966")]
	[Header("Debug")]
	public bool InDebug;

	[Cpp2IlInjected.FieldOffset(Offset = "0x179")]
	[Cpp2IlInjected.Token(Token = "0x4000967")]
	public bool DebugTargets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x17A")]
	[Cpp2IlInjected.Token(Token = "0x4000968")]
	public bool DebugPositions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x17B")]
	[Cpp2IlInjected.Token(Token = "0x4000969")]
	public bool DebugForces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x400096A")]
	private Collider[] _hitColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x400096B")]
	private int _collidersFound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
	[Cpp2IlInjected.Token(Token = "0x400096C")]
	private List<Rigidbody> targets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
	[Cpp2IlInjected.Token(Token = "0x400096D")]
	private Vector3 oldEnviromentTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A4")]
	[Cpp2IlInjected.Token(Token = "0x400096E")]
	private Vector3 newEnviromentTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B0")]
	[Cpp2IlInjected.Token(Token = "0x400096F")]
	private RaycastHit[] targetingHit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B8")]
	[Cpp2IlInjected.Token(Token = "0x4000970")]
	private int tentacleLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1BC")]
	[Cpp2IlInjected.Token(Token = "0x4000971")]
	private int ignoreAllLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C0")]
	[Cpp2IlInjected.Token(Token = "0x4000972")]
	private Vector3 searchAreaPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1CC")]
	[Cpp2IlInjected.Token(Token = "0x4000973")]
	private Vector3 searchAreaForward;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D8")]
	[Cpp2IlInjected.Token(Token = "0x4000974")]
	private bool gameStarted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1DC")]
	[Cpp2IlInjected.Token(Token = "0x4000975")]
	private float InterestTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E0")]
	[Cpp2IlInjected.Token(Token = "0x4000976")]
	private GameObject grabbedObject;

	[Cpp2IlInjected.Token(Token = "0x6000A87")]
	[Cpp2IlInjected.Address(RVA = "0x764F40", Offset = "0x763F40", VA = "0x180764F40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A88")]
	[Cpp2IlInjected.Address(RVA = "0x7656E0", Offset = "0x7646E0", VA = "0x1807656E0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A89")]
	[Cpp2IlInjected.Address(RVA = "0x7657E0", Offset = "0x7647E0", VA = "0x1807657E0")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8A")]
	[Cpp2IlInjected.Address(RVA = "0x7657F0", Offset = "0x7647F0", VA = "0x1807657F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8B")]
	[Cpp2IlInjected.Address(RVA = "0x765B70", Offset = "0x764B70", VA = "0x180765B70")]
	private void UpdateTentacle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8C")]
	[Cpp2IlInjected.Address(RVA = "0x766330", Offset = "0x765330", VA = "0x180766330")]
	private void Idle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8D")]
	[Cpp2IlInjected.Address(RVA = "0x766530", Offset = "0x765530", VA = "0x180766530")]
	private void AttackingTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8E")]
	[Cpp2IlInjected.Address(RVA = "0x7667D0", Offset = "0x7657D0", VA = "0x1807667D0")]
	private void AttackingEnvironment()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A8F")]
	[Cpp2IlInjected.Address(RVA = "0x766A70", Offset = "0x765A70", VA = "0x180766A70")]
	private void Retreating()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A90")]
	[Cpp2IlInjected.Address(RVA = "0x766B00", Offset = "0x765B00", VA = "0x180766B00")]
	private void Flailing()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A91")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Shruging()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A92")]
	[Cpp2IlInjected.Address(RVA = "0x766CA0", Offset = "0x765CA0", VA = "0x180766CA0")]
	private void FindTargets()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A93")]
	[Cpp2IlInjected.Address(RVA = "0x7672B0", Offset = "0x7662B0", VA = "0x1807672B0")]
	public void FindNewFlailTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A94")]
	[Cpp2IlInjected.Address(RVA = "0x7673B0", Offset = "0x7663B0", VA = "0x1807673B0")]
	public void UpdateSegmentsFixed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A95")]
	[Cpp2IlInjected.Address(RVA = "0x7676E0", Offset = "0x7666E0", VA = "0x1807676E0")]
	public void ShrugTentacle(Vector3 ShrugDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A96")]
	[Cpp2IlInjected.Address(RVA = "0x767780", Offset = "0x766780", VA = "0x180767780")]
	public void AttackNewTarget(Rigidbody target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A97")]
	[Cpp2IlInjected.Address(RVA = "0x767810", Offset = "0x766810", VA = "0x180767810")]
	public void SetGrabbedObject(GameObject newGrabbedObject)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A98")]
	[Cpp2IlInjected.Address(RVA = "0x767830", Offset = "0x766830", VA = "0x180767830")]
	public bool CanGrabObject(GameObject newGrabbedObject)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000A99")]
	[Cpp2IlInjected.Address(RVA = "0x767A20", Offset = "0x766A20", VA = "0x180767A20")]
	public void ReleaseTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A9A")]
	[Cpp2IlInjected.Address(RVA = "0x767DC0", Offset = "0x766DC0", VA = "0x180767DC0")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A9B")]
	[Cpp2IlInjected.Address(RVA = "0x7681D0", Offset = "0x7671D0", VA = "0x1807681D0")]
	private static void DrawLocationCross(Vector3 location, Color color, float size = 1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A9C")]
	[Cpp2IlInjected.Address(RVA = "0x7684B0", Offset = "0x7674B0", VA = "0x1807684B0")]
	public TentacleController()
	{
	}
}
