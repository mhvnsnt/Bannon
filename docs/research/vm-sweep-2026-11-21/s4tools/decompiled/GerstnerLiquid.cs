using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000259")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class GerstnerLiquid : Liquid
{
	[Cpp2IlInjected.Token(Token = "0x4000C33")]
	private static readonly int WaveDistID;

	[Cpp2IlInjected.Token(Token = "0x4000C34")]
	private static readonly int WaveSteepnessID;

	[Cpp2IlInjected.Token(Token = "0x4000C35")]
	private static readonly int WaveCountID;

	[Cpp2IlInjected.Token(Token = "0x4000C36")]
	private static readonly int WaveDirectionID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000C37")]
	public Material material;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000C38")]
	private bool initalised;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000C39")]
	public float _WaveHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000C3A")]
	public float _WaveDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000C3B")]
	public float _WaveSteepness;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000C3C")]
	public int _WaveCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000C3D")]
	public Vector4 _WaveDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x4000C3E")]
	public float offset;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000C3F")]
	public float multiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x4000C40")]
	[SyncVar(hook = "OnCustomTimeChange")]
	private float customTime;

	[Cpp2IlInjected.Token(Token = "0x4000C41")]
	public static readonly int MAX_WAVE_COUNT;

	[Cpp2IlInjected.Token(Token = "0x1700010A")]
	public float CustomTime
	{
		[Cpp2IlInjected.Token(Token = "0x6000C36")]
		[Cpp2IlInjected.Address(RVA = "0x7A0FC0", Offset = "0x79FFC0", VA = "0x1807A0FC0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000C37")]
		[Cpp2IlInjected.Address(RVA = "0x7A10C0", Offset = "0x7A00C0", VA = "0x1807A10C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700010B")]
	public float NetworkcustomTime
	{
		[Cpp2IlInjected.Token(Token = "0x6000C41")]
		[Cpp2IlInjected.Address(RVA = "0x7A2060", Offset = "0x7A1060", VA = "0x1807A2060")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000C42")]
		[Cpp2IlInjected.Address(RVA = "0x7A2070", Offset = "0x7A1070", VA = "0x1807A2070")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000C38")]
	[Cpp2IlInjected.Address(RVA = "0x7A11C0", Offset = "0x7A01C0", VA = "0x1807A11C0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C39")]
	[Cpp2IlInjected.Address(RVA = "0x7A13A0", Offset = "0x7A03A0", VA = "0x1807A13A0")]
	private void OnCustomTimeChange(float newTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C3A")]
	[Cpp2IlInjected.Address(RVA = "0x7A1400", Offset = "0x7A0400", VA = "0x1807A1400")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C3B")]
	[Cpp2IlInjected.Address(RVA = "0x7A1450", Offset = "0x7A0450", VA = "0x1807A1450")]
	private void SetMaterialParams()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C3C")]
	[Cpp2IlInjected.Address(RVA = "0x7A1610", Offset = "0x7A0610", VA = "0x1807A1610", Slot = "22")]
	public override float GetSurfaceHeight(SimpleBuoyancy buoyancy)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000C3D")]
	[Cpp2IlInjected.Address(RVA = "0x7A1C40", Offset = "0x7A0C40", VA = "0x1807A1C40")]
	private new void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C3E")]
	[Cpp2IlInjected.Address(RVA = "0x7A1E00", Offset = "0x7A0E00", VA = "0x1807A1E00")]
	public GerstnerLiquid()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C40")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C43")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000C44")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000C45")]
	[Cpp2IlInjected.Address(RVA = "0x7A2160", Offset = "0x7A1160", VA = "0x1807A2160", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000C46")]
	[Cpp2IlInjected.Address(RVA = "0x7A2210", Offset = "0x7A1210", VA = "0x1807A2210", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C47")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
