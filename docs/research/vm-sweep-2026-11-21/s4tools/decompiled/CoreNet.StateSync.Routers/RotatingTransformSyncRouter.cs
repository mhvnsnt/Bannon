using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers.Mappings;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000424")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class RotatingTransformSyncRouter : BaseSyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400164C")]
	[SyncVar]
	private short _PositionX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6A")]
	[Cpp2IlInjected.Token(Token = "0x400164D")]
	[SyncVar]
	private short _PositionY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x400164E")]
	[SyncVar]
	private short _PositionZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6E")]
	[Cpp2IlInjected.Token(Token = "0x400164F")]
	[SyncVar]
	private short _RotationX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001650")]
	[SyncVar]
	private short _RotationY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x72")]
	[Cpp2IlInjected.Token(Token = "0x4001651")]
	[SyncVar]
	private short _RotationZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001652")]
	[SyncVar]
	private short _RotationW;

	[Cpp2IlInjected.FieldOffset(Offset = "0x76")]
	[Cpp2IlInjected.Token(Token = "0x4001653")]
	[SyncVar]
	private short _ScaleX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001654")]
	[SyncVar]
	private short _ScaleY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7A")]
	[Cpp2IlInjected.Token(Token = "0x4001655")]
	[SyncVar]
	private short _ScaleZ;

	[Cpp2IlInjected.Token(Token = "0x4001656")]
	public static float DefaultSyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4001657")]
	public bool CustomSyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001658")]
	[Tooltip("Larger ranges will be of lower networked fidelity")]
	public float SyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001659")]
	protected Vector3 _PrevPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400165A")]
	protected Quaternion _PrevQuaternion;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400165B")]
	protected Vector3 _PrevScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400165C")]
	protected SyncMapping _PositionMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400165D")]
	protected SyncMapping _RotationMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400165E")]
	protected SyncMapping _ScaleMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x400165F")]
	protected TransformSync _syncCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001660")]
	protected Vector3 scaleStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4001661")]
	protected Vector3 reconPosStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001662")]
	protected Vector3 reconScaleStorage;

	[Cpp2IlInjected.Token(Token = "0x170001C2")]
	public short PositionX
	{
		[Cpp2IlInjected.Token(Token = "0x600168C")]
		[Cpp2IlInjected.Address(RVA = "0x4AD630", Offset = "0x4AC630", VA = "0x1804AD630")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600168D")]
		[Cpp2IlInjected.Address(RVA = "0x4AD640", Offset = "0x4AC640", VA = "0x1804AD640")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C3")]
	public short PositionY
	{
		[Cpp2IlInjected.Token(Token = "0x600168E")]
		[Cpp2IlInjected.Address(RVA = "0x4AD6B0", Offset = "0x4AC6B0", VA = "0x1804AD6B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600168F")]
		[Cpp2IlInjected.Address(RVA = "0x4AD6C0", Offset = "0x4AC6C0", VA = "0x1804AD6C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C4")]
	public short PositionZ
	{
		[Cpp2IlInjected.Token(Token = "0x6001690")]
		[Cpp2IlInjected.Address(RVA = "0x4AD730", Offset = "0x4AC730", VA = "0x1804AD730")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001691")]
		[Cpp2IlInjected.Address(RVA = "0x4AD740", Offset = "0x4AC740", VA = "0x1804AD740")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C5")]
	public short RotationX
	{
		[Cpp2IlInjected.Token(Token = "0x6001692")]
		[Cpp2IlInjected.Address(RVA = "0x4AD7B0", Offset = "0x4AC7B0", VA = "0x1804AD7B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001693")]
		[Cpp2IlInjected.Address(RVA = "0x4AD7C0", Offset = "0x4AC7C0", VA = "0x1804AD7C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C6")]
	public short RotationY
	{
		[Cpp2IlInjected.Token(Token = "0x6001694")]
		[Cpp2IlInjected.Address(RVA = "0x4AD830", Offset = "0x4AC830", VA = "0x1804AD830")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001695")]
		[Cpp2IlInjected.Address(RVA = "0x4AD840", Offset = "0x4AC840", VA = "0x1804AD840")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C7")]
	public short RotationZ
	{
		[Cpp2IlInjected.Token(Token = "0x6001696")]
		[Cpp2IlInjected.Address(RVA = "0x4AD8B0", Offset = "0x4AC8B0", VA = "0x1804AD8B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001697")]
		[Cpp2IlInjected.Address(RVA = "0x4AD8C0", Offset = "0x4AC8C0", VA = "0x1804AD8C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C8")]
	public short RotationW
	{
		[Cpp2IlInjected.Token(Token = "0x6001698")]
		[Cpp2IlInjected.Address(RVA = "0x4AD930", Offset = "0x4AC930", VA = "0x1804AD930")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001699")]
		[Cpp2IlInjected.Address(RVA = "0x4AD940", Offset = "0x4AC940", VA = "0x1804AD940")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001C9")]
	public short ScaleX
	{
		[Cpp2IlInjected.Token(Token = "0x600169A")]
		[Cpp2IlInjected.Address(RVA = "0x4AD9B0", Offset = "0x4AC9B0", VA = "0x1804AD9B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600169B")]
		[Cpp2IlInjected.Address(RVA = "0x4AD9C0", Offset = "0x4AC9C0", VA = "0x1804AD9C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CA")]
	public short ScaleY
	{
		[Cpp2IlInjected.Token(Token = "0x600169C")]
		[Cpp2IlInjected.Address(RVA = "0x4ADA30", Offset = "0x4ACA30", VA = "0x1804ADA30")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600169D")]
		[Cpp2IlInjected.Address(RVA = "0x4ADA40", Offset = "0x4ACA40", VA = "0x1804ADA40")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CB")]
	public short ScaleZ
	{
		[Cpp2IlInjected.Token(Token = "0x600169E")]
		[Cpp2IlInjected.Address(RVA = "0x4ADAB0", Offset = "0x4ACAB0", VA = "0x1804ADAB0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600169F")]
		[Cpp2IlInjected.Address(RVA = "0x4ADAC0", Offset = "0x4ACAC0", VA = "0x1804ADAC0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CC")]
	public short Network_PositionX
	{
		[Cpp2IlInjected.Token(Token = "0x60016B1")]
		[Cpp2IlInjected.Address(RVA = "0x4AD630", Offset = "0x4AC630", VA = "0x1804AD630")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016B2")]
		[Cpp2IlInjected.Address(RVA = "0x4AF4E0", Offset = "0x4AE4E0", VA = "0x1804AF4E0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CD")]
	public short Network_PositionY
	{
		[Cpp2IlInjected.Token(Token = "0x60016B3")]
		[Cpp2IlInjected.Address(RVA = "0x4AD6B0", Offset = "0x4AC6B0", VA = "0x1804AD6B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016B4")]
		[Cpp2IlInjected.Address(RVA = "0x4AF540", Offset = "0x4AE540", VA = "0x1804AF540")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CE")]
	public short Network_PositionZ
	{
		[Cpp2IlInjected.Token(Token = "0x60016B5")]
		[Cpp2IlInjected.Address(RVA = "0x4AD730", Offset = "0x4AC730", VA = "0x1804AD730")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016B6")]
		[Cpp2IlInjected.Address(RVA = "0x4AF5A0", Offset = "0x4AE5A0", VA = "0x1804AF5A0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001CF")]
	public short Network_RotationX
	{
		[Cpp2IlInjected.Token(Token = "0x60016B7")]
		[Cpp2IlInjected.Address(RVA = "0x4AD7B0", Offset = "0x4AC7B0", VA = "0x1804AD7B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016B8")]
		[Cpp2IlInjected.Address(RVA = "0x4AF600", Offset = "0x4AE600", VA = "0x1804AF600")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D0")]
	public short Network_RotationY
	{
		[Cpp2IlInjected.Token(Token = "0x60016B9")]
		[Cpp2IlInjected.Address(RVA = "0x4AD830", Offset = "0x4AC830", VA = "0x1804AD830")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016BA")]
		[Cpp2IlInjected.Address(RVA = "0x4AF660", Offset = "0x4AE660", VA = "0x1804AF660")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D1")]
	public short Network_RotationZ
	{
		[Cpp2IlInjected.Token(Token = "0x60016BB")]
		[Cpp2IlInjected.Address(RVA = "0x4AD8B0", Offset = "0x4AC8B0", VA = "0x1804AD8B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016BC")]
		[Cpp2IlInjected.Address(RVA = "0x4AF6C0", Offset = "0x4AE6C0", VA = "0x1804AF6C0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D2")]
	public short Network_RotationW
	{
		[Cpp2IlInjected.Token(Token = "0x60016BD")]
		[Cpp2IlInjected.Address(RVA = "0x4AD930", Offset = "0x4AC930", VA = "0x1804AD930")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016BE")]
		[Cpp2IlInjected.Address(RVA = "0x4AF720", Offset = "0x4AE720", VA = "0x1804AF720")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D3")]
	public short Network_ScaleX
	{
		[Cpp2IlInjected.Token(Token = "0x60016BF")]
		[Cpp2IlInjected.Address(RVA = "0x4AD9B0", Offset = "0x4AC9B0", VA = "0x1804AD9B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016C0")]
		[Cpp2IlInjected.Address(RVA = "0x4AF780", Offset = "0x4AE780", VA = "0x1804AF780")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D4")]
	public short Network_ScaleY
	{
		[Cpp2IlInjected.Token(Token = "0x60016C1")]
		[Cpp2IlInjected.Address(RVA = "0x4ADA30", Offset = "0x4ACA30", VA = "0x1804ADA30")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016C2")]
		[Cpp2IlInjected.Address(RVA = "0x4AF7E0", Offset = "0x4AE7E0", VA = "0x1804AF7E0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D5")]
	public short Network_ScaleZ
	{
		[Cpp2IlInjected.Token(Token = "0x60016C3")]
		[Cpp2IlInjected.Address(RVA = "0x4ADAB0", Offset = "0x4ACAB0", VA = "0x1804ADAB0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x60016C4")]
		[Cpp2IlInjected.Address(RVA = "0x4AF840", Offset = "0x4AE840", VA = "0x1804AF840")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60016A0")]
	[Cpp2IlInjected.Address(RVA = "0x4ADB30", Offset = "0x4ACB30", VA = "0x1804ADB30", Slot = "27")]
	protected override void InitMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A1")]
	[Cpp2IlInjected.Address(RVA = "0x4ADD70", Offset = "0x4ACD70", VA = "0x1804ADD70", Slot = "24")]
	protected override void InitSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A2")]
	[Cpp2IlInjected.Address(RVA = "0x4ADD90", Offset = "0x4ACD90", VA = "0x1804ADD90", Slot = "31")]
	protected override void PostSyncSet(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A3")]
	[Cpp2IlInjected.Address(RVA = "0x4ADDA0", Offset = "0x4ACDA0", VA = "0x1804ADDA0")]
	private void CacheCurrentTransform()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A4")]
	[Cpp2IlInjected.Address(RVA = "0x4AE400", Offset = "0x4AD400", VA = "0x1804AE400", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016A5")]
	[Cpp2IlInjected.Address(RVA = "0x4AE4F0", Offset = "0x4AD4F0", VA = "0x1804AE4F0")]
	[Server]
	public void ForceSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A6")]
	[Cpp2IlInjected.Address(RVA = "0x4AE5D0", Offset = "0x4AD5D0", VA = "0x1804AE5D0", Slot = "30")]
	[Server]
	protected override void CalculateMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A7")]
	[Cpp2IlInjected.Address(RVA = "0x4AE8F0", Offset = "0x4AD8F0", VA = "0x1804AE8F0", Slot = "29")]
	[Client]
	protected override void UpdateState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A8")]
	[Cpp2IlInjected.Address(RVA = "0x4AEB50", Offset = "0x4ADB50", VA = "0x1804AEB50", Slot = "33")]
	protected virtual void CalculatePositionMappings(Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016A9")]
	[Cpp2IlInjected.Address(RVA = "0x4AECE0", Offset = "0x4ADCE0", VA = "0x1804AECE0", Slot = "34")]
	protected virtual void CalculateRotationMappings(Quaternion rotation)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016AA")]
	[Cpp2IlInjected.Address(RVA = "0x4AEEE0", Offset = "0x4ADEE0", VA = "0x1804AEEE0")]
	protected void CalculateScaleMappings(Vector3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016AB")]
	[Cpp2IlInjected.Address(RVA = "0x4AF080", Offset = "0x4AE080", VA = "0x1804AF080", Slot = "35")]
	protected virtual Vector3 GetRecontructedPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60016AC")]
	[Cpp2IlInjected.Address(RVA = "0x4AF170", Offset = "0x4AE170", VA = "0x1804AF170", Slot = "36")]
	protected virtual Vector3 GetReconstructedScale()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60016AD")]
	[Cpp2IlInjected.Address(RVA = "0x4AF260", Offset = "0x4AE260", VA = "0x1804AF260", Slot = "37")]
	protected virtual Quaternion GetRecontructedRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x60016AE")]
	[Cpp2IlInjected.Address(RVA = "0x4AF3C0", Offset = "0x4AE3C0", VA = "0x1804AF3C0")]
	public RotatingTransformSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016B0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016C5")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60016C6")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60016C7")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8B0", Offset = "0x4AE8B0", VA = "0x1804AF8B0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60016C8")]
	[Cpp2IlInjected.Address(RVA = "0x4AFC10", Offset = "0x4AEC10", VA = "0x1804AFC10", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016C9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
