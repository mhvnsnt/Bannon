using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using DG.Tweening;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Gamemodes.CTF;

[Cpp2IlInjected.Token(Token = "0x20005D4")]
public class FlagCapturePoint : NetworkBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20005D5")]
	public struct RenderTarget
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E38")]
		public Renderer renderer;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001E39")]
		public int materialIndex;
	}

	[Cpp2IlInjected.Token(Token = "0x20005D6")]
	public delegate void FlagCaptureHandler(FlagCapturePoint flagCP, Flag flag);

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001E33")]
	[SerializeField]
	private RenderTarget[] _targetRenderers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001E34")]
	private Material[] _targetMaterials;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001E35")]
	private Sequence[] flashSequence;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001E36")]
	[SyncVar(hook = "GangIDChanged")]
	private int _gangID;

	[Cpp2IlInjected.Token(Token = "0x4001E37")]
	private static int kRpcRpcFlashColor;

	[Cpp2IlInjected.Token(Token = "0x17000339")]
	private Material[] TargetMaterial
	{
		[Cpp2IlInjected.Token(Token = "0x6002299")]
		[Cpp2IlInjected.Address(RVA = "0x5B3020", Offset = "0x5B2020", VA = "0x1805B3020")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700033A")]
	public int GangID
	{
		[Cpp2IlInjected.Token(Token = "0x600229A")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600229B")]
		[Cpp2IlInjected.Address(RVA = "0x5B3290", Offset = "0x5B2290", VA = "0x1805B3290")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700033B")]
	public int Network_gangID
	{
		[Cpp2IlInjected.Token(Token = "0x60022A4")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60022A5")]
		[Cpp2IlInjected.Address(RVA = "0x5B3C20", Offset = "0x5B2C20", VA = "0x1805B3C20")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400006B")]
	public static event FlagCaptureHandler OnFlagCapture
	{
		[Cpp2IlInjected.Token(Token = "0x6002297")]
		[Cpp2IlInjected.Address(RVA = "0x5B2E40", Offset = "0x5B1E40", VA = "0x1805B2E40")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002298")]
		[Cpp2IlInjected.Address(RVA = "0x5B2F30", Offset = "0x5B1F30", VA = "0x1805B2F30")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002296")]
	[Cpp2IlInjected.Address(RVA = "0x5B2DE0", Offset = "0x5B1DE0", VA = "0x1805B2DE0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600229C")]
	[Cpp2IlInjected.Address(RVA = "0x5B32A0", Offset = "0x5B22A0", VA = "0x1805B32A0")]
	public void GangIDChanged(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600229D")]
	[Cpp2IlInjected.Address(RVA = "0x5B33E0", Offset = "0x5B23E0", VA = "0x1805B33E0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600229E")]
	[Cpp2IlInjected.Address(RVA = "0x5B34A0", Offset = "0x5B24A0", VA = "0x1805B34A0")]
	private void UpdateColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600229F")]
	[Cpp2IlInjected.Address(RVA = "0x5B38F0", Offset = "0x5B28F0", VA = "0x1805B38F0")]
	public void OnTriggerEnter(Collider col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A0")]
	[Cpp2IlInjected.Address(RVA = "0x5B3AF0", Offset = "0x5B2AF0", VA = "0x1805B3AF0")]
	[ClientRpc]
	private void RpcFlashColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A1")]
	[Cpp2IlInjected.Address(RVA = "0x5B3B00", Offset = "0x5B2B00", VA = "0x1805B3B00")]
	private void FlashColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A2")]
	[Cpp2IlInjected.Address(RVA = "0x5B3BA0", Offset = "0x5B2BA0", VA = "0x1805B3BA0")]
	public FlagCapturePoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A6")]
	[Cpp2IlInjected.Address(RVA = "0x5B3D30", Offset = "0x5B2D30", VA = "0x1805B3D30")]
	protected static void InvokeRpcRpcFlashColor(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A7")]
	[Cpp2IlInjected.Address(RVA = "0x5B3E50", Offset = "0x5B2E50", VA = "0x1805B3E50")]
	public void CallRpcFlashColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A8")]
	[Cpp2IlInjected.Address(RVA = "0x5B4070", Offset = "0x5B3070", VA = "0x1805B4070")]
	static FlagCapturePoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022A9")]
	[Cpp2IlInjected.Address(RVA = "0x5B41B0", Offset = "0x5B31B0", VA = "0x1805B41B0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60022AA")]
	[Cpp2IlInjected.Address(RVA = "0x5B4240", Offset = "0x5B3240", VA = "0x1805B4240", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022AB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
