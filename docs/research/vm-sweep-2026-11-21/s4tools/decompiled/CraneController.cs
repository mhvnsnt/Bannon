using System.Runtime.InteropServices;
using Audio;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x200021F")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class CraneController : NetworkBehaviour, IControlHandeler_DriveTarget
{
	[Cpp2IlInjected.Token(Token = "0x2000220")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000A5B")]
		idle,
		[Cpp2IlInjected.Token(Token = "0x4000A5C")]
		movingToActive,
		[Cpp2IlInjected.Token(Token = "0x4000A5D")]
		active,
		[Cpp2IlInjected.Token(Token = "0x4000A5E")]
		movingToIdle
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000A10")]
	[SyncVar]
	public float dampedArmSyncPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000A11")]
	[SyncVar]
	private float distanceFromCenter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000A12")]
	public bool hasUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x4000A13")]
	public bool seatActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000A14")]
	public Rigidbody machineDeck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000A15")]
	public Rigidbody craneBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000A16")]
	public Rigidbody craneArm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000A17")]
	public Rigidbody[] craneCableParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000A18")]
	public Rigidbody seat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000A19")]
	public Rigidbody leftStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000A1A")]
	public Rigidbody rightStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000A1B")]
	public Transform seatProxy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000A1C")]
	public Transform craneTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000A1D")]
	public float seatTranslateDamping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000A1E")]
	public float seatRotateDamping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000A1F")]
	public float machineDeckDamping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000A20")]
	public float armMovementDamping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000A21")]
	public Transform seatNode_idle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000A22")]
	public Transform seatNode_moving;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000A23")]
	public Transform seatNode_active;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000A24")]
	public Transform[] actorProxyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000A25")]
	public float fakeSwingForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4000A26")]
	public float resetDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000A27")]
	public CMVcamTargeter cameraTargeterRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000A28")]
	public GeneralAudioData translateAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000A29")]
	public GeneralAudioData rotateAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000A2A")]
	[Header("Engine Smoke")]
	public ParticleSystem[] EngineSmokeStacks;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000A2B")]
	public float MinSmokeRate;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4000A2C")]
	public float MaxSMokeRate;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000A2D")]
	public int startBurstcount;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4000A2E")]
	public float IdleParticleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000A2F")]
	public float ActiveParticleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4000A30")]
	public Color IdleColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x4000A31")]
	public Color ActiveColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x4000A32")]
	private bool startBurst;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4000A33")]
	private AudioController.PooledAudioSource translateAudioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4000A34")]
	private AudioController.PooledAudioSource rotateAudioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4000A35")]
	private Animator animator;

	[Cpp2IlInjected.Token(Token = "0x4000A36")]
	private const string CRANE_ARM_MOVE_ANIM = "CraneArmMove";

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4000A37")]
	[Header("Physics Sync")]
	public Transform MainJib;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4000A38")]
	public Rigidbody MainJibRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4000A39")]
	public Transform Linkage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4000A3A")]
	public Rigidbody LinkageRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4000A3B")]
	public Transform CounterWeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4000A3C")]
	public Rigidbody CounterWeightRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4000A3D")]
	public Transform TieBack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4000A3E")]
	public Rigidbody TieBackRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4000A3F")]
	public Transform HeadJib;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4000A40")]
	public Rigidbody HeadJibRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x4000A41")]
	public Transform pistonStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x4000A42")]
	public Rigidbody pistonStartRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
	[Cpp2IlInjected.Token(Token = "0x4000A43")]
	public Transform pistonMiddle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
	[Cpp2IlInjected.Token(Token = "0x4000A44")]
	public Rigidbody pistonMiddleRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4000A45")]
	public Transform pistonEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A8")]
	[Cpp2IlInjected.Token(Token = "0x4000A46")]
	public Rigidbody pistonEndRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B0")]
	[Cpp2IlInjected.Token(Token = "0x4000A47")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B4")]
	[Cpp2IlInjected.Token(Token = "0x4000A48")]
	public bool moveBackground;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B8")]
	[Cpp2IlInjected.Token(Token = "0x4000A49")]
	public Transform cameraOffsetRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C0")]
	[Cpp2IlInjected.Token(Token = "0x4000A4A")]
	public Transform[] cameraOffsetNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C8")]
	[Cpp2IlInjected.Token(Token = "0x4000A4B")]
	private Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D0")]
	[Cpp2IlInjected.Token(Token = "0x4000A4C")]
	private ConfigurableJoint hipJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D8")]
	[Cpp2IlInjected.Token(Token = "0x4000A4D")]
	private ConfigurableJoint leftHandJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E0")]
	[Cpp2IlInjected.Token(Token = "0x4000A4E")]
	private ConfigurableJoint rightHandJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E8")]
	[Cpp2IlInjected.Token(Token = "0x4000A4F")]
	private Vector3 lastVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1F4")]
	[Cpp2IlInjected.Token(Token = "0x4000A50")]
	private Vector3 craneCenter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x200")]
	[Cpp2IlInjected.Token(Token = "0x4000A51")]
	private Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20C")]
	[Cpp2IlInjected.Token(Token = "0x4000A52")]
	private Vector3 targetDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x218")]
	[Cpp2IlInjected.Token(Token = "0x4000A53")]
	private Quaternion targetRotation;

	[Cpp2IlInjected.Token(Token = "0x4000A54")]
	private static float CRANE_ARM_MAX;

	[Cpp2IlInjected.Token(Token = "0x4000A55")]
	private static float CRANE_ARM_MIN;

	[Cpp2IlInjected.Token(Token = "0x4000A56")]
	private static float MAX_DIST;

	[Cpp2IlInjected.Token(Token = "0x4000A57")]
	private static float ARM_SPEED;

	[Cpp2IlInjected.Token(Token = "0x4000A58")]
	private static float ROTATION_SPEED;

	[Cpp2IlInjected.FieldOffset(Offset = "0x228")]
	[Cpp2IlInjected.Token(Token = "0x4000A59")]
	private Vector3 rotationAngle;

	[Cpp2IlInjected.Token(Token = "0x170000F3")]
	public float NetworkdampedArmSyncPosition
	{
		[Cpp2IlInjected.Token(Token = "0x6000B01")]
		[Cpp2IlInjected.Address(RVA = "0x3E9960", Offset = "0x3E8960", VA = "0x1803E9960")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B02")]
		[Cpp2IlInjected.Address(RVA = "0x77C240", Offset = "0x77B240", VA = "0x18077C240")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000F4")]
	public float NetworkdistanceFromCenter
	{
		[Cpp2IlInjected.Token(Token = "0x6000B03")]
		[Cpp2IlInjected.Address(RVA = "0x77C2A0", Offset = "0x77B2A0", VA = "0x18077C2A0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B04")]
		[Cpp2IlInjected.Address(RVA = "0x77C2B0", Offset = "0x77B2B0", VA = "0x18077C2B0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000AEF")]
	[Cpp2IlInjected.Address(RVA = "0x774040", Offset = "0x773040", VA = "0x180774040")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF0")]
	[Cpp2IlInjected.Address(RVA = "0x774D00", Offset = "0x773D00", VA = "0x180774D00")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF1")]
	[Cpp2IlInjected.Address(RVA = "0x7756C0", Offset = "0x7746C0", VA = "0x1807756C0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF2")]
	[Cpp2IlInjected.Address(RVA = "0x778120", Offset = "0x777120", VA = "0x180778120")]
	private void UpdateSeatPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF3")]
	[Cpp2IlInjected.Address(RVA = "0x779210", Offset = "0x778210", VA = "0x180779210")]
	private void UpdateArmPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF4")]
	[Cpp2IlInjected.Address(RVA = "0x779E20", Offset = "0x778E20", VA = "0x180779E20")]
	private void UpdateTargetRotation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF5")]
	[Cpp2IlInjected.Address(RVA = "0x77A080", Offset = "0x779080", VA = "0x18077A080")]
	public void MoveActorPart(Transform actorPart, Transform actorProxyPart)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF6")]
	[Cpp2IlInjected.Address(RVA = "0x77A210", Offset = "0x779210", VA = "0x18077A210")]
	public void AttachToSeat(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF7")]
	[Cpp2IlInjected.Address(RVA = "0x77B640", Offset = "0x77A640", VA = "0x18077B640")]
	public void RemoveFromSeat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF8")]
	[Cpp2IlInjected.Address(RVA = "0x77B7D0", Offset = "0x77A7D0", VA = "0x18077B7D0")]
	private void ResetSeat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AF9")]
	[Cpp2IlInjected.Address(RVA = "0x77B7E0", Offset = "0x77A7E0", VA = "0x18077B7E0")]
	private void MakeWeak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AFA")]
	[Cpp2IlInjected.Address(RVA = "0x77B930", Offset = "0x77A930", VA = "0x18077B930")]
	private void SetEngineSmokeSpeed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AFB")]
	[Cpp2IlInjected.Address(RVA = "0x77BB20", Offset = "0x77AB20", VA = "0x18077BB20")]
	private void SetEngineSmokeRate(bool StartBurst = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AFC")]
	[Cpp2IlInjected.Address(RVA = "0x77BDE0", Offset = "0x77ADE0", VA = "0x18077BDE0")]
	private void SetEngineSmokeColour(Color newCol)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AFD")]
	[Cpp2IlInjected.Address(RVA = "0x77BF30", Offset = "0x77AF30", VA = "0x18077BF30", Slot = "22")]
	public void ReleaseDriveTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AFE")]
	[Cpp2IlInjected.Address(RVA = "0x77C0A0", Offset = "0x77B0A0", VA = "0x18077C0A0")]
	public CraneController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B00")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B05")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000B06")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000B07")]
	[Cpp2IlInjected.Address(RVA = "0x77C310", Offset = "0x77B310", VA = "0x18077C310", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000B08")]
	[Cpp2IlInjected.Address(RVA = "0x77C420", Offset = "0x77B420", VA = "0x18077C420", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B09")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
