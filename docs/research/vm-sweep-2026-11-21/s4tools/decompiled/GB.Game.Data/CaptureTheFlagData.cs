using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;

namespace GB.Game.Data;

[Cpp2IlInjected.Token(Token = "0x2000686")]
[CreateAssetMenu(fileName = "CaptureTheFlagData", menuName = "Gang Beasts/Data/Game/Capture The Flag Data", order = 1)]
public class CaptureTheFlagData : ScriptableObject, IDataRegister
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400218C")]
	[SerializeField]
	private GameObject _flagObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400218D")]
	[SerializeField]
	private int _flagCount;

	[Cpp2IlInjected.Token(Token = "0x170003E1")]
	public GameObject Flag
	{
		[Cpp2IlInjected.Token(Token = "0x6002749")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003E2")]
	public int FlagCount
	{
		[Cpp2IlInjected.Token(Token = "0x600274A")]
		[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600274B")]
	[Cpp2IlInjected.Address(RVA = "0x608C10", Offset = "0x607C10", VA = "0x180608C10", Slot = "4")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600274C")]
	[Cpp2IlInjected.Address(RVA = "0x608D30", Offset = "0x607D30", VA = "0x180608D30", Slot = "5")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600274D")]
	[Cpp2IlInjected.Address(RVA = "0x608E50", Offset = "0x607E50", VA = "0x180608E50")]
	public CaptureTheFlagData()
	{
	}
}
