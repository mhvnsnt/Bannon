using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Ring;

[Cpp2IlInjected.Token(Token = "0x2000546")]
public class StageScreenPartManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B77")]
	[SerializeField]
	private Camera _backCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001B78")]
	[SerializeField]
	private List<StageScreenPart> _parts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B79")]
	private int _activeScreen;

	[Cpp2IlInjected.Token(Token = "0x17000297")]
	public Camera BackCamera
	{
		[Cpp2IlInjected.Token(Token = "0x6001E5B")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E5C")]
	[Cpp2IlInjected.Address(RVA = "0x564D20", Offset = "0x563D20", VA = "0x180564D20")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E5D")]
	[Cpp2IlInjected.Address(RVA = "0x564DD0", Offset = "0x563DD0", VA = "0x180564DD0")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E5E")]
	[Cpp2IlInjected.Address(RVA = "0x564E80", Offset = "0x563E80", VA = "0x180564E80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E5F")]
	[Cpp2IlInjected.Address(RVA = "0x564FF0", Offset = "0x563FF0", VA = "0x180564FF0")]
	public bool UpdateActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E60")]
	[Cpp2IlInjected.Address(RVA = "0x5650F0", Offset = "0x5640F0", VA = "0x1805650F0")]
	public void ChangeActive(int i)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E61")]
	[Cpp2IlInjected.Address(RVA = "0x5651C0", Offset = "0x5641C0", VA = "0x1805651C0")]
	public StageScreenPartManager()
	{
	}
}
