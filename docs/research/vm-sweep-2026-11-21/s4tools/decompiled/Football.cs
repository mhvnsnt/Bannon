using Cpp2IlInjected;
using Femur;
using GB.Networking.Utils.Spawn;
using UnityEngine;
using UnityEngine.Networking;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x2000144")]
public class Football : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400050C")]
	private Transform targetTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400050D")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400050E")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400050F")]
	private MeshRenderer thisRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000510")]
	private Vector3 cachedScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000511")]
	public Collider thisCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000512")]
	private Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000513")]
	[FormerlySerializedAs("particleSystem")]
	public ParticleSystem ballParticleSystem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000514")]
	public AudioClip[] popClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000515")]
	public AudioClip[] raspClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000516")]
	private bool popped;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000517")]
	private InteractableObject interactableObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000518")]
	private GBSpawnPoint spawnPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000519")]
	private bool kick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA1")]
	[Cpp2IlInjected.Token(Token = "0x400051A")]
	private bool head;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x400051B")]
	private float power;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400051C")]
	private float resetDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x400051D")]
	private Vector3 lastDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400051E")]
	private float verticalForceDamperTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400051F")]
	public CMTargetObject CameraHelperTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000520")]
	private Vector3 _CamResetVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000521")]
	private bool _ResetCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD5")]
	[Cpp2IlInjected.Token(Token = "0x4000522")]
	private bool _isGoldenBall;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000523")]
	private float _shrinkRateXZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4000524")]
	private float _shrinkRateY;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000525")]
	private float _goldenShrinkRateXZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4000526")]
	private float _goldenShrinkRateY;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000527")]
	public Material defaultMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000528")]
	public Material overtimeMaterial;

	[Cpp2IlInjected.Token(Token = "0x4000529")]
	private static int kRpcRpcSetBallColor;

	[Cpp2IlInjected.Token(Token = "0x400052A")]
	private static int kRpcRpcOnBallPopped;

	[Cpp2IlInjected.Token(Token = "0x400052B")]
	private static int kRpcRpcOnResetBall;

	[Cpp2IlInjected.Token(Token = "0x170000A1")]
	public bool HasPopped
	{
		[Cpp2IlInjected.Token(Token = "0x60006A5")]
		[Cpp2IlInjected.Address(RVA = "0x583080", Offset = "0x582080", VA = "0x180583080")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60006A6")]
	[Cpp2IlInjected.Address(RVA = "0x6AF400", Offset = "0x6AE400", VA = "0x1806AF400")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006A7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006A8")]
	[Cpp2IlInjected.Address(RVA = "0x6AF670", Offset = "0x6AE670", VA = "0x1806AF670")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006A9")]
	[Cpp2IlInjected.Address(RVA = "0x6B1650", Offset = "0x6B0650", VA = "0x1806B1650")]
	public void SetSpawnPoint(GBSpawnPoint spawn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AA")]
	[Cpp2IlInjected.Address(RVA = "0x6B1790", Offset = "0x6B0790", VA = "0x1806B1790")]
	private void OnTriggerStay(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AB")]
	[Cpp2IlInjected.Address(RVA = "0x6B18E0", Offset = "0x6B08E0", VA = "0x1806B18E0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AC")]
	[Cpp2IlInjected.Address(RVA = "0x6B24D0", Offset = "0x6B14D0", VA = "0x1806B24D0")]
	[ContextMenu("Pop Ball")]
	public void PopBall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AD")]
	[Cpp2IlInjected.Address(RVA = "0x6B28D0", Offset = "0x6B18D0", VA = "0x1806B28D0")]
	public void FocusOnResetPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AE")]
	[Cpp2IlInjected.Address(RVA = "0x6B2E20", Offset = "0x6B1E20", VA = "0x1806B2E20")]
	public void InitCameraTracking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006AF")]
	[Cpp2IlInjected.Address(RVA = "0x6B2E90", Offset = "0x6B1E90", VA = "0x1806B2E90")]
	public void DisableCameraTracking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B0")]
	[Cpp2IlInjected.Address(RVA = "0x6B2EB0", Offset = "0x6B1EB0", VA = "0x1806B2EB0")]
	public void EnableCameraTracking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B1")]
	[Cpp2IlInjected.Address(RVA = "0x6B2ED0", Offset = "0x6B1ED0", VA = "0x1806B2ED0")]
	public void ResetBall(bool overtime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B2")]
	[Cpp2IlInjected.Address(RVA = "0x6B32D0", Offset = "0x6B22D0", VA = "0x1806B32D0")]
	[ClientRpc]
	private void RpcSetBallColor(bool overtime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B3")]
	[Cpp2IlInjected.Address(RVA = "0x6B3350", Offset = "0x6B2350", VA = "0x1806B3350")]
	[ClientRpc]
	private void RpcOnBallPopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B4")]
	[Cpp2IlInjected.Address(RVA = "0x6B3710", Offset = "0x6B2710", VA = "0x1806B3710")]
	[ClientRpc]
	private void RpcOnResetBall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B5")]
	[Cpp2IlInjected.Address(RVA = "0x6B3780", Offset = "0x6B2780", VA = "0x1806B3780")]
	public Football()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B7")]
	[Cpp2IlInjected.Address(RVA = "0x6B3860", Offset = "0x6B2860", VA = "0x1806B3860")]
	protected static void InvokeRpcRpcSetBallColor(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B8")]
	[Cpp2IlInjected.Address(RVA = "0x6B3A20", Offset = "0x6B2A20", VA = "0x1806B3A20")]
	protected static void InvokeRpcRpcOnBallPopped(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006B9")]
	[Cpp2IlInjected.Address(RVA = "0x6B3B40", Offset = "0x6B2B40", VA = "0x1806B3B40")]
	protected static void InvokeRpcRpcOnResetBall(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006BA")]
	[Cpp2IlInjected.Address(RVA = "0x6B3CB0", Offset = "0x6B2CB0", VA = "0x1806B3CB0")]
	public void CallRpcSetBallColor(bool overtime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006BB")]
	[Cpp2IlInjected.Address(RVA = "0x6B3EF0", Offset = "0x6B2EF0", VA = "0x1806B3EF0")]
	public void CallRpcOnBallPopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006BC")]
	[Cpp2IlInjected.Address(RVA = "0x6B4110", Offset = "0x6B3110", VA = "0x1806B4110")]
	public void CallRpcOnResetBall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006BD")]
	[Cpp2IlInjected.Address(RVA = "0x6B4330", Offset = "0x6B3330", VA = "0x1806B4330")]
	static Football()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006BE")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60006BF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006C0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
