using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000230")]
public class Elevators_Car : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000231")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000ADA")]
		Stop,
		[Cpp2IlInjected.Token(Token = "0x4000ADB")]
		ForcedStop,
		[Cpp2IlInjected.Token(Token = "0x4000ADC")]
		Move,
		[Cpp2IlInjected.Token(Token = "0x4000ADD")]
		Freefall
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000AB3")]
	public Transform floorCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000AB4")]
	public Elevators_Logic logic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000AB5")]
	public Rigidbody car;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000AB6")]
	public Transform[] breaks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000AB7")]
	public float BrakesActiveDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000AB8")]
	public float BrakesInactiveDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000AB9")]
	public ParticleSystem[] sparks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000ABA")]
	public MeshRenderer[] sparkLights;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000ABB")]
	public Transform[] clockwiseWheels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000ABC")]
	public Transform[] anticlockwiseWheels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000ABD")]
	public Rigidbody outerLeftDoor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000ABE")]
	public Rigidbody innerLeftDoor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000ABF")]
	public Rigidbody outerRightDoor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000AC0")]
	public Rigidbody innerRightDoor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000AC1")]
	public Light carLight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000AC2")]
	private Joint cachedCarJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000AC3")]
	public Elevators_Cable[] leftCables;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000AC4")]
	public Rigidbody leftCableRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000AC5")]
	private bool _leftCableHasSnapped;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000AC6")]
	public Elevators_Cable[] rightCables;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000AC7")]
	public Rigidbody rightCableRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000AC8")]
	private bool _rightCableHasSnapped;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD1")]
	[Cpp2IlInjected.Token(Token = "0x4000AC9")]
	[SyncVar]
	public bool breaksActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD2")]
	[Cpp2IlInjected.Token(Token = "0x4000ACA")]
	public bool doorsActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD3")]
	[Cpp2IlInjected.Token(Token = "0x4000ACB")]
	private bool doorsToggle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000ACC")]
	[SyncVar]
	public bool hasPower;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD5")]
	[Cpp2IlInjected.Token(Token = "0x4000ACD")]
	[SyncVar]
	public bool malfunctioning;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000ACE")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4000ACF")]
	[SyncVar]
	private float totalSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000AD0")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000AD1")]
	public float[] floors;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000AD2")]
	[SyncVar]
	public float targetFloor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4000AD3")]
	public bool moving;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF5")]
	[Cpp2IlInjected.Token(Token = "0x4000AD4")]
	public bool floorChangeLock;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4000AD5")]
	private float carVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x4000AD6")]
	private bool fall;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFD")]
	[Cpp2IlInjected.Token(Token = "0x4000AD7")]
	private bool _roundBlock;

	[Cpp2IlInjected.Token(Token = "0x4000AD8")]
	private static int kRpcRpc_PlayBreakSound;

	[Cpp2IlInjected.Token(Token = "0x170000FA")]
	public bool leftCableHasSnapped
	{
		[Cpp2IlInjected.Token(Token = "0x6000B50")]
		[Cpp2IlInjected.Address(RVA = "0x782370", Offset = "0x781370", VA = "0x180782370")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B51")]
		[Cpp2IlInjected.Address(RVA = "0x782380", Offset = "0x781380", VA = "0x180782380")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000FB")]
	public bool rightCableHasSnapped
	{
		[Cpp2IlInjected.Token(Token = "0x6000B53")]
		[Cpp2IlInjected.Address(RVA = "0x6A2B90", Offset = "0x6A1B90", VA = "0x1806A2B90")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B54")]
		[Cpp2IlInjected.Address(RVA = "0x782490", Offset = "0x781490", VA = "0x180782490")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000FC")]
	public bool NetworkbreaksActive
	{
		[Cpp2IlInjected.Token(Token = "0x6000B6A")]
		[Cpp2IlInjected.Address(RVA = "0x786E50", Offset = "0x785E50", VA = "0x180786E50")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B6B")]
		[Cpp2IlInjected.Address(RVA = "0x786E60", Offset = "0x785E60", VA = "0x180786E60")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000FD")]
	public bool NetworkhasPower
	{
		[Cpp2IlInjected.Token(Token = "0x6000B6C")]
		[Cpp2IlInjected.Address(RVA = "0x786EC0", Offset = "0x785EC0", VA = "0x180786EC0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B6D")]
		[Cpp2IlInjected.Address(RVA = "0x786ED0", Offset = "0x785ED0", VA = "0x180786ED0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000FE")]
	public bool Networkmalfunctioning
	{
		[Cpp2IlInjected.Token(Token = "0x6000B6E")]
		[Cpp2IlInjected.Address(RVA = "0x786F30", Offset = "0x785F30", VA = "0x180786F30")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B6F")]
		[Cpp2IlInjected.Address(RVA = "0x786F40", Offset = "0x785F40", VA = "0x180786F40")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000FF")]
	public float NetworktotalSpeed
	{
		[Cpp2IlInjected.Token(Token = "0x6000B70")]
		[Cpp2IlInjected.Address(RVA = "0x786FA0", Offset = "0x785FA0", VA = "0x180786FA0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B71")]
		[Cpp2IlInjected.Address(RVA = "0x786FB0", Offset = "0x785FB0", VA = "0x180786FB0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000100")]
	public float NetworktargetFloor
	{
		[Cpp2IlInjected.Token(Token = "0x6000B72")]
		[Cpp2IlInjected.Address(RVA = "0x787010", Offset = "0x786010", VA = "0x180787010")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000B73")]
		[Cpp2IlInjected.Address(RVA = "0x787020", Offset = "0x786020", VA = "0x180787020")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000B52")]
	[Cpp2IlInjected.Address(RVA = "0x782420", Offset = "0x781420", VA = "0x180782420")]
	private void OnLeftCableSnap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B55")]
	[Cpp2IlInjected.Address(RVA = "0x782530", Offset = "0x781530", VA = "0x180782530")]
	private void OnRightCableSnap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B56")]
	[Cpp2IlInjected.Address(RVA = "0x7825A0", Offset = "0x7815A0", VA = "0x1807825A0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B57")]
	[Cpp2IlInjected.Address(RVA = "0x7827D0", Offset = "0x7817D0", VA = "0x1807827D0")]
	private void OnGameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B58")]
	[Cpp2IlInjected.Address(RVA = "0x7829A0", Offset = "0x7819A0", VA = "0x1807829A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B59")]
	[Cpp2IlInjected.Address(RVA = "0x782BD0", Offset = "0x781BD0", VA = "0x180782BD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5A")]
	[Cpp2IlInjected.Address(RVA = "0x782E60", Offset = "0x781E60", VA = "0x180782E60")]
	[ContextMenu("Break Cable - Right")]
	private void BreakCableRight()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5B")]
	[Cpp2IlInjected.Address(RVA = "0x782EF0", Offset = "0x781EF0", VA = "0x180782EF0")]
	[ContextMenu("Break Cable - Left")]
	private void BreakCableLeft()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5C")]
	[Cpp2IlInjected.Address(RVA = "0x782F80", Offset = "0x781F80", VA = "0x180782F80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5D")]
	[Cpp2IlInjected.Address(RVA = "0x783290", Offset = "0x782290", VA = "0x180783290")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5E")]
	[Cpp2IlInjected.Address(RVA = "0x7835C0", Offset = "0x7825C0", VA = "0x1807835C0")]
	private void BreaksCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B5F")]
	[Cpp2IlInjected.Address(RVA = "0x783B30", Offset = "0x782B30", VA = "0x180783B30")]
	private void SparksCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B60")]
	[Cpp2IlInjected.Address(RVA = "0x783E40", Offset = "0x782E40", VA = "0x180783E40")]
	private void WheelsCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B61")]
	[Cpp2IlInjected.Address(RVA = "0x784D60", Offset = "0x783D60", VA = "0x180784D60")]
	private void DoorsAndLightsCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B62")]
	[Cpp2IlInjected.Address(RVA = "0x785BB0", Offset = "0x784BB0", VA = "0x180785BB0")]
	private void FloorsCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B63")]
	[Cpp2IlInjected.Address(RVA = "0x7867B0", Offset = "0x7857B0", VA = "0x1807867B0")]
	public void ChangeTargetFloor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B64")]
	[Cpp2IlInjected.Address(RVA = "0x786960", Offset = "0x785960", VA = "0x180786960")]
	private void ResetFloorChangeLock()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B65")]
	[Cpp2IlInjected.Address(RVA = "0x786970", Offset = "0x785970", VA = "0x180786970")]
	[ContextMenu("Fall")]
	public void Fall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B66")]
	[Cpp2IlInjected.Address(RVA = "0x786980", Offset = "0x785980", VA = "0x180786980")]
	public void PlayBreakSound(Elevators_Cable cable, int sound, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B67")]
	[Cpp2IlInjected.Address(RVA = "0x786D30", Offset = "0x785D30", VA = "0x180786D30")]
	[ClientRpc]
	public void Rpc_PlayBreakSound(int index, int sound, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B68")]
	[Cpp2IlInjected.Address(RVA = "0x786DD0", Offset = "0x785DD0", VA = "0x180786DD0")]
	public Elevators_Car()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B69")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B74")]
	[Cpp2IlInjected.Address(RVA = "0x787080", Offset = "0x786080", VA = "0x180787080")]
	protected static void InvokeRpcRpc_PlayBreakSound(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B75")]
	[Cpp2IlInjected.Address(RVA = "0x787290", Offset = "0x786290", VA = "0x180787290")]
	public void CallRpc_PlayBreakSound(int index, int sound, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B76")]
	[Cpp2IlInjected.Address(RVA = "0x7874F0", Offset = "0x7864F0", VA = "0x1807874F0")]
	static Elevators_Car()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B77")]
	[Cpp2IlInjected.Address(RVA = "0x787630", Offset = "0x786630", VA = "0x180787630", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000B78")]
	[Cpp2IlInjected.Address(RVA = "0x787850", Offset = "0x786850", VA = "0x180787850", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B79")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
