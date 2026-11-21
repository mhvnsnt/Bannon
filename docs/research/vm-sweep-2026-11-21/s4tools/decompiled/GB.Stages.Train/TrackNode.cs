using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x2000533")]
public class TrackNode : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001AE6")]
	[SerializeField]
	private Transform _transformCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001AE7")]
	[SerializeField]
	private TrackNode _nextPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001AE8")]
	[SerializeField]
	private float _arrivalArea;

	[Cpp2IlInjected.Token(Token = "0x1700028A")]
	public Transform TargetLoc
	{
		[Cpp2IlInjected.Token(Token = "0x6001DB9")]
		[Cpp2IlInjected.Address(RVA = "0x5565A0", Offset = "0x5555A0", VA = "0x1805565A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700028B")]
	public TrackNode NextPoint
	{
		[Cpp2IlInjected.Token(Token = "0x6001DBA")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001DBB")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DD0", Offset = "0x3D4DD0", VA = "0x1803D5DD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700028C")]
	public float Area
	{
		[Cpp2IlInjected.Token(Token = "0x6001DBC")]
		[Cpp2IlInjected.Address(RVA = "0x5566D0", Offset = "0x5556D0", VA = "0x1805566D0")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001DBD")]
	[Cpp2IlInjected.Address(RVA = "0x5566E0", Offset = "0x5556E0", VA = "0x1805566E0")]
	public TrackNode()
	{
	}
}
