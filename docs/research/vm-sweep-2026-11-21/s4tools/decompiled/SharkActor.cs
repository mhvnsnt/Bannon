using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000253")]
public class SharkActor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000254")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000C1E")]
		Sleeping,
		[Cpp2IlInjected.Token(Token = "0x4000C1F")]
		Searching,
		[Cpp2IlInjected.Token(Token = "0x4000C20")]
		Attacking,
		[Cpp2IlInjected.Token(Token = "0x4000C21")]
		Breaching,
		[Cpp2IlInjected.Token(Token = "0x4000C22")]
		Carrying,
		[Cpp2IlInjected.Token(Token = "0x4000C23")]
		Retreating,
		[Cpp2IlInjected.Token(Token = "0x4000C24")]
		Diving
	}

	[Cpp2IlInjected.Token(Token = "0x2000255")]
	public enum BreachState
	{
		[Cpp2IlInjected.Token(Token = "0x4000C26")]
		Inactive,
		[Cpp2IlInjected.Token(Token = "0x4000C27")]
		Travelling,
		[Cpp2IlInjected.Token(Token = "0x4000C28")]
		Diving,
		[Cpp2IlInjected.Token(Token = "0x4000C29")]
		Breaching,
		[Cpp2IlInjected.Token(Token = "0x4000C2A")]
		Attacking
	}

	[Cpp2IlInjected.Token(Token = "0x2000256")]
	public enum CollisionType
	{
		[Cpp2IlInjected.Token(Token = "0x4000C2C")]
		Enter,
		[Cpp2IlInjected.Token(Token = "0x4000C2D")]
		Stay,
		[Cpp2IlInjected.Token(Token = "0x4000C2E")]
		Exit
	}

	[Cpp2IlInjected.Token(Token = "0x4000BD4")]
	[HideInInspector]
	public static int frameCountStart;

	[Cpp2IlInjected.Token(Token = "0x4000BD5")]
	[HideInInspector]
	public static readonly int OVERLAP_TEST_FRAME_DELAY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000BD6")]
	[Header("Status")]
	public int startDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000BD7")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000BD8")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000BD9")]
	public float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000BDA")]
	public bool inWater;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000BDB")]
	public Rigidbody rigidbodyInMouth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000BDC")]
	public FixedJoint biteJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000BDD")]
	public GeneralAudioData openMouthAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000BDE")]
	public GeneralAudioData closeMouthAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000BDF")]
	public State nextState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000BE0")]
	public State currentState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000BE1")]
	public State lastState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000BE2")]
	public BreachState breachState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000BE3")]
	[Space]
	public float stateTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000BE4")]
	[Space]
	public float minSleepingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000BE5")]
	public float maxSleepingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000BE6")]
	public float sleepTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000BE7")]
	[Space]
	public float minSearchingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000BE8")]
	public float maxSearchingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000BE9")]
	public float searchTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4000BEA")]
	[Space]
	public float minAttackingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000BEB")]
	public float maxAttackingTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000BEC")]
	public float attackTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000BED")]
	[Header("Physics")]
	public float onLandMovementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000BEE")]
	public float onLandHopStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000BEF")]
	[Space]
	public float inWaterMovementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000BF0")]
	public float inWaterLeapStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000BF1")]
	public float inWaterDiveStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4000BF2")]
	[Space]
	public float maxVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000BF3")]
	public float upForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000BF4")]
	[Space]
	public SimpleBuoyancy torsoBuoyancy;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000BF5")]
	public SimpleBuoyancy[] sharksBuoyancy;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000BF6")]
	public float surfaceSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000BF7")]
	public Rigidbody[] sharksRigidbodys;

	[Cpp2IlInjected.Token(Token = "0x4000BF8")]
	[Header("Targeting")]
	public static List<Actor> actorsInSphere;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000BF9")]
	public LayerMask targetingLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4000BFA")]
	public float searchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000BFB")]
	public Transform[] searchNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000BFC")]
	public Transform[] retreatNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000BFD")]
	public Transform[] diveNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000BFE")]
	public Transform[] breachNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000BFF")]
	public float breachDepth;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4000C00")]
	public float breachHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4000C01")]
	private ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4000C02")]
	[Header("Parts")]
	public Rigidbody torso;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4000C03")]
	public Rigidbody head;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4000C04")]
	public Rigidbody jaw;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4000C05")]
	public Rigidbody neck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4000C06")]
	public Rigidbody leftPectoralFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4000C07")]
	public Rigidbody rightPectoralFin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4000C08")]
	public Rigidbody tailStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4000C09")]
	public Rigidbody tailMid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4000C0A")]
	public Rigidbody tailEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4000C0B")]
	private float idleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x4000C0C")]
	private float unconsciousTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4000C0D")]
	private float moveTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x154")]
	[Cpp2IlInjected.Token(Token = "0x4000C0E")]
	private float breachTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4000C0F")]
	private int step;

	[Cpp2IlInjected.FieldOffset(Offset = "0x15C")]
	[Cpp2IlInjected.Token(Token = "0x4000C10")]
	private int currentSearchNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4000C11")]
	private bool searchDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x164")]
	[Cpp2IlInjected.Token(Token = "0x4000C12")]
	private Vector3 nodeVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4000C13")]
	private Collider[] _hitColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4000C14")]
	private int _collidersFound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x4000C15")]
	private Rigidbody target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x4000C16")]
	private Vector3 destination;

	[Cpp2IlInjected.FieldOffset(Offset = "0x194")]
	[Cpp2IlInjected.Token(Token = "0x4000C17")]
	private Vector3 currentNodeDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4000C18")]
	private Vector3 lastNodeDirrection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1AC")]
	[Cpp2IlInjected.Token(Token = "0x4000C19")]
	private bool useBuoyancy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1AD")]
	[Cpp2IlInjected.Token(Token = "0x4000C1A")]
	private bool run;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1AE")]
	[Cpp2IlInjected.Token(Token = "0x4000C1B")]
	private bool mouthOpen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B0")]
	[Cpp2IlInjected.Token(Token = "0x4000C1C")]
	private int frameCount;

	[Cpp2IlInjected.Token(Token = "0x6000C19")]
	[Cpp2IlInjected.Address(RVA = "0x798A00", Offset = "0x797A00", VA = "0x180798A00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1A")]
	[Cpp2IlInjected.Address(RVA = "0x798DF0", Offset = "0x797DF0", VA = "0x180798DF0")]
	private void FindTargetTicker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1B")]
	[Cpp2IlInjected.Address(RVA = "0x798E10", Offset = "0x797E10", VA = "0x180798E10")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1C")]
	[Cpp2IlInjected.Address(RVA = "0x799C70", Offset = "0x798C70", VA = "0x180799C70")]
	private void CheckHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1D")]
	[Cpp2IlInjected.Address(RVA = "0x799D90", Offset = "0x798D90", VA = "0x180799D90")]
	private void Sleeping()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1E")]
	[Cpp2IlInjected.Address(RVA = "0x799F20", Offset = "0x798F20", VA = "0x180799F20")]
	private void Searching()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C1F")]
	[Cpp2IlInjected.Address(RVA = "0x79A630", Offset = "0x799630", VA = "0x18079A630")]
	private void Attacking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C20")]
	[Cpp2IlInjected.Address(RVA = "0x79ACA0", Offset = "0x799CA0", VA = "0x18079ACA0")]
	private void Breaching()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C21")]
	[Cpp2IlInjected.Address(RVA = "0x79B4B0", Offset = "0x79A4B0", VA = "0x18079B4B0")]
	private void Carrying()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C22")]
	[Cpp2IlInjected.Address(RVA = "0x79BBF0", Offset = "0x79ABF0", VA = "0x18079BBF0")]
	private void Retreating()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C23")]
	[Cpp2IlInjected.Address(RVA = "0x79C220", Offset = "0x79B220", VA = "0x18079C220")]
	private void Diving()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C24")]
	[Cpp2IlInjected.Address(RVA = "0x79D2E0", Offset = "0x79C2E0", VA = "0x18079D2E0")]
	private void MoveOnLand(Vector3 targetDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C25")]
	[Cpp2IlInjected.Address(RVA = "0x79E6D0", Offset = "0x79D6D0", VA = "0x18079E6D0")]
	private void MoveInWater(Vector3 targetDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C26")]
	[Cpp2IlInjected.Address(RVA = "0x79EF00", Offset = "0x79DF00", VA = "0x18079EF00")]
	private void LookAtTarget(Vector3 targetDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C27")]
	[Cpp2IlInjected.Address(RVA = "0x79F2F0", Offset = "0x79E2F0", VA = "0x18079F2F0")]
	private void OpenMouth(Vector3 targetDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C28")]
	[Cpp2IlInjected.Address(RVA = "0x79F840", Offset = "0x79E840", VA = "0x18079F840")]
	private void CloseMouth(Vector3 targetDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C29")]
	[Cpp2IlInjected.Address(RVA = "0x79FD90", Offset = "0x79ED90", VA = "0x18079FD90")]
	private int FindClosestNode(Transform[] nodes)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2A")]
	[Cpp2IlInjected.Address(RVA = "0x79FFC0", Offset = "0x79EFC0", VA = "0x18079FFC0")]
	private void FindTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2B")]
	[Cpp2IlInjected.Address(RVA = "0x7A01D0", Offset = "0x79F1D0", VA = "0x1807A01D0")]
	private void CheckDamage(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2C")]
	[Cpp2IlInjected.Address(RVA = "0x7A0580", Offset = "0x79F580", VA = "0x1807A0580")]
	private void SetBuoyancy(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2D")]
	[Cpp2IlInjected.Address(RVA = "0x7A05D0", Offset = "0x79F5D0", VA = "0x1807A05D0")]
	private void Buoyancy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2E")]
	[Cpp2IlInjected.Address(RVA = "0x7A07E0", Offset = "0x79F7E0", VA = "0x1807A07E0")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C2F")]
	[Cpp2IlInjected.Address(RVA = "0x7A09C0", Offset = "0x79F9C0", VA = "0x1807A09C0")]
	public void DelayedStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C30")]
	[Cpp2IlInjected.Address(RVA = "0x7A0A70", Offset = "0x79FA70", VA = "0x1807A0A70")]
	public SharkActor()
	{
	}
}
