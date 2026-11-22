using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers.Mappings;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000429")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class TransformSyncRouter : BaseSyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001673")]
	[SyncVar]
	private short _PositionX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6A")]
	[Cpp2IlInjected.Token(Token = "0x4001674")]
	[SyncVar]
	private short _PositionY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001675")]
	[SyncVar]
	private short _PositionZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6E")]
	[Cpp2IlInjected.Token(Token = "0x4001676")]
	[SyncVar]
	private short _RotationX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001677")]
	[SyncVar]
	private short _RotationY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x72")]
	[Cpp2IlInjected.Token(Token = "0x4001678")]
	[SyncVar]
	private short _RotationZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001679")]
	[SyncVar]
	private short _ScaleX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x76")]
	[Cpp2IlInjected.Token(Token = "0x400167A")]
	[SyncVar]
	private short _ScaleY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400167B")]
	[SyncVar]
	private short _ScaleZ;

	[Cpp2IlInjected.Token(Token = "0x400167C")]
	public static float DefaultSyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7A")]
	[Cpp2IlInjected.Token(Token = "0x400167D")]
	public bool CustomSyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x400167E")]
	[Tooltip("Larger ranges will be of lower networked fidelity")]
	public float SyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400167F")]
	protected Vector3 _PrevPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4001680")]
	public Vector3 _PrevRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001681")]
	protected Quaternion _PrevQuaternion;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001682")]
	protected Vector3 _PrevScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001683")]
	protected SyncMapping _PositionMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001684")]
	protected SyncMapping _RotationMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001685")]
	protected SyncMapping _ScaleMapping;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001686")]
	protected TransformSync _syncCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001687")]
	protected Vector3 eulAngStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4001688")]
	protected Vector3 scaleStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001689")]
	protected Vector3 reconPosStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x400168A")]
	protected Vector3 reconScaleStorage;

	[Cpp2IlInjected.Token(Token = "0x170001DA")]
	public short PositionX
	{
		[Cpp2IlInjected.Token(Token = "0x600170B")]
		[Cpp2IlInjected.Address(RVA = "0x4AD630", Offset = "0x4AC630", VA = "0x1804AD630")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600170C")]
		[Cpp2IlInjected.Address(RVA = "0x4B2E00", Offset = "0x4B1E00", VA = "0x1804B2E00")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001DB")]
	public short PositionY
	{
		[Cpp2IlInjected.Token(Token = "0x600170D")]
		[Cpp2IlInjected.Address(RVA = "0x4AD6B0", Offset = "0x4AC6B0", VA = "0x1804AD6B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600170E")]
		[Cpp2IlInjected.Address(RVA = "0x4B2E70", Offset = "0x4B1E70", VA = "0x1804B2E70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001DC")]
	public short PositionZ
	{
		[Cpp2IlInjected.Token(Token = "0x600170F")]
		[Cpp2IlInjected.Address(RVA = "0x4AD730", Offset = "0x4AC730", VA = "0x1804AD730")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001710")]
		[Cpp2IlInjected.Address(RVA = "0x4B2EE0", Offset = "0x4B1EE0", VA = "0x1804B2EE0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001DD")]
	public short RotationX
	{
		[Cpp2IlInjected.Token(Token = "0x6001711")]
		[Cpp2IlInjected.Address(RVA = "0x4AD7B0", Offset = "0x4AC7B0", VA = "0x1804AD7B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001712")]
		[Cpp2IlInjected.Address(RVA = "0x4B2F50", Offset = "0x4B1F50", VA = "0x1804B2F50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001DE")]
	public short RotationY
	{
		[Cpp2IlInjected.Token(Token = "0x6001713")]
		[Cpp2IlInjected.Address(RVA = "0x4AD830", Offset = "0x4AC830", VA = "0x1804AD830")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001714")]
		[Cpp2IlInjected.Address(RVA = "0x4B2FC0", Offset = "0x4B1FC0", VA = "0x1804B2FC0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001DF")]
	public short RotationZ
	{
		[Cpp2IlInjected.Token(Token = "0x6001715")]
		[Cpp2IlInjected.Address(RVA = "0x4AD8B0", Offset = "0x4AC8B0", VA = "0x1804AD8B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001716")]
		[Cpp2IlInjected.Address(RVA = "0x4B3030", Offset = "0x4B2030", VA = "0x1804B3030")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E0")]
	public short ScaleX
	{
		[Cpp2IlInjected.Token(Token = "0x6001717")]
		[Cpp2IlInjected.Address(RVA = "0x4AD930", Offset = "0x4AC930", VA = "0x1804AD930")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001718")]
		[Cpp2IlInjected.Address(RVA = "0x4B30A0", Offset = "0x4B20A0", VA = "0x1804B30A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E1")]
	public short ScaleY
	{
		[Cpp2IlInjected.Token(Token = "0x6001719")]
		[Cpp2IlInjected.Address(RVA = "0x4AD9B0", Offset = "0x4AC9B0", VA = "0x1804AD9B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600171A")]
		[Cpp2IlInjected.Address(RVA = "0x4B3110", Offset = "0x4B2110", VA = "0x1804B3110")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E2")]
	public short ScaleZ
	{
		[Cpp2IlInjected.Token(Token = "0x600171B")]
		[Cpp2IlInjected.Address(RVA = "0x4ADA30", Offset = "0x4ACA30", VA = "0x1804ADA30")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600171C")]
		[Cpp2IlInjected.Address(RVA = "0x4B3180", Offset = "0x4B2180", VA = "0x1804B3180")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E3")]
	public short Network_PositionX
	{
		[Cpp2IlInjected.Token(Token = "0x600172E")]
		[Cpp2IlInjected.Address(RVA = "0x4AD630", Offset = "0x4AC630", VA = "0x1804AD630")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600172F")]
		[Cpp2IlInjected.Address(RVA = "0x4B4960", Offset = "0x4B3960", VA = "0x1804B4960")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E4")]
	public short Network_PositionY
	{
		[Cpp2IlInjected.Token(Token = "0x6001730")]
		[Cpp2IlInjected.Address(RVA = "0x4AD6B0", Offset = "0x4AC6B0", VA = "0x1804AD6B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001731")]
		[Cpp2IlInjected.Address(RVA = "0x4B49C0", Offset = "0x4B39C0", VA = "0x1804B49C0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E5")]
	public short Network_PositionZ
	{
		[Cpp2IlInjected.Token(Token = "0x6001732")]
		[Cpp2IlInjected.Address(RVA = "0x4AD730", Offset = "0x4AC730", VA = "0x1804AD730")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001733")]
		[Cpp2IlInjected.Address(RVA = "0x4B4A20", Offset = "0x4B3A20", VA = "0x1804B4A20")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E6")]
	public short Network_RotationX
	{
		[Cpp2IlInjected.Token(Token = "0x6001734")]
		[Cpp2IlInjected.Address(RVA = "0x4AD7B0", Offset = "0x4AC7B0", VA = "0x1804AD7B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001735")]
		[Cpp2IlInjected.Address(RVA = "0x4B4A80", Offset = "0x4B3A80", VA = "0x1804B4A80")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E7")]
	public short Network_RotationY
	{
		[Cpp2IlInjected.Token(Token = "0x6001736")]
		[Cpp2IlInjected.Address(RVA = "0x4AD830", Offset = "0x4AC830", VA = "0x1804AD830")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001737")]
		[Cpp2IlInjected.Address(RVA = "0x4B4AE0", Offset = "0x4B3AE0", VA = "0x1804B4AE0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E8")]
	public short Network_RotationZ
	{
		[Cpp2IlInjected.Token(Token = "0x6001738")]
		[Cpp2IlInjected.Address(RVA = "0x4AD8B0", Offset = "0x4AC8B0", VA = "0x1804AD8B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x6001739")]
		[Cpp2IlInjected.Address(RVA = "0x4B4B40", Offset = "0x4B3B40", VA = "0x1804B4B40")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001E9")]
	public short Network_ScaleX
	{
		[Cpp2IlInjected.Token(Token = "0x600173A")]
		[Cpp2IlInjected.Address(RVA = "0x4AD930", Offset = "0x4AC930", VA = "0x1804AD930")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600173B")]
		[Cpp2IlInjected.Address(RVA = "0x4B4BA0", Offset = "0x4B3BA0", VA = "0x1804B4BA0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001EA")]
	public short Network_ScaleY
	{
		[Cpp2IlInjected.Token(Token = "0x600173C")]
		[Cpp2IlInjected.Address(RVA = "0x4AD9B0", Offset = "0x4AC9B0", VA = "0x1804AD9B0")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600173D")]
		[Cpp2IlInjected.Address(RVA = "0x4B4C00", Offset = "0x4B3C00", VA = "0x1804B4C00")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001EB")]
	public short Network_ScaleZ
	{
		[Cpp2IlInjected.Token(Token = "0x600173E")]
		[Cpp2IlInjected.Address(RVA = "0x4ADA30", Offset = "0x4ACA30", VA = "0x1804ADA30")]
		get
		{
			return default(short);
		}
		[Cpp2IlInjected.Token(Token = "0x600173F")]
		[Cpp2IlInjected.Address(RVA = "0x4B4C60", Offset = "0x4B3C60", VA = "0x1804B4C60")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600171D")]
	[Cpp2IlInjected.Address(RVA = "0x4B31F0", Offset = "0x4B21F0", VA = "0x1804B31F0", Slot = "27")]
	protected override void InitMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600171E")]
	[Cpp2IlInjected.Address(RVA = "0x4B3430", Offset = "0x4B2430", VA = "0x1804B3430", Slot = "24")]
	protected override void InitSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600171F")]
	[Cpp2IlInjected.Address(RVA = "0x4B3450", Offset = "0x4B2450", VA = "0x1804B3450", Slot = "31")]
	protected override void PostSyncSet(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001720")]
	[Cpp2IlInjected.Address(RVA = "0x4B3460", Offset = "0x4B2460", VA = "0x1804B3460")]
	private void CacheCurrentTransform()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001721")]
	[Cpp2IlInjected.Address(RVA = "0x4B3AC0", Offset = "0x4B2AC0", VA = "0x1804B3AC0", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001722")]
	[Cpp2IlInjected.Address(RVA = "0x4B3BB0", Offset = "0x4B2BB0", VA = "0x1804B3BB0")]
	[Server]
	public void ForceSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001723")]
	[Cpp2IlInjected.Address(RVA = "0x4B3C90", Offset = "0x4B2C90", VA = "0x1804B3C90", Slot = "30")]
	[Server]
	protected override void CalculateMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001724")]
	[Cpp2IlInjected.Address(RVA = "0x4B3E40", Offset = "0x4B2E40", VA = "0x1804B3E40", Slot = "29")]
	[Client]
	protected override void UpdateState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001725")]
	[Cpp2IlInjected.Address(RVA = "0x4B40A0", Offset = "0x4B30A0", VA = "0x1804B40A0", Slot = "33")]
	protected virtual void CalculatePositionMappings(Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001726")]
	[Cpp2IlInjected.Address(RVA = "0x4B4170", Offset = "0x4B3170", VA = "0x1804B4170", Slot = "34")]
	protected virtual void CalculateRotationMappings(Quaternion rotation)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001727")]
	[Cpp2IlInjected.Address(RVA = "0x4B4320", Offset = "0x4B3320", VA = "0x1804B4320")]
	protected void CalculateScaleMappings(Vector3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001728")]
	[Cpp2IlInjected.Address(RVA = "0x4B44C0", Offset = "0x4B34C0", VA = "0x1804B44C0", Slot = "35")]
	protected virtual Vector3 GetRecontructedPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001729")]
	[Cpp2IlInjected.Address(RVA = "0x4B45B0", Offset = "0x4B35B0", VA = "0x1804B45B0", Slot = "36")]
	protected virtual Vector3 GetReconstructedScale()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600172A")]
	[Cpp2IlInjected.Address(RVA = "0x4B46A0", Offset = "0x4B36A0", VA = "0x1804B46A0", Slot = "37")]
	protected virtual Quaternion GetRecontructedRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x600172B")]
	[Cpp2IlInjected.Address(RVA = "0x4B4800", Offset = "0x4B3800", VA = "0x1804B4800")]
	public TransformSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600172D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001740")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001741")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001742")]
	[Cpp2IlInjected.Address(RVA = "0x4B2750", Offset = "0x4B1750", VA = "0x1804B2750", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001743")]
	[Cpp2IlInjected.Address(RVA = "0x4B4CC0", Offset = "0x4B3CC0", VA = "0x1804B4CC0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001744")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
