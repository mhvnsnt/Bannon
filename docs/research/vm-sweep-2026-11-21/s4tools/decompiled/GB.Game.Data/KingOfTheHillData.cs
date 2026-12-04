using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;

namespace GB.Game.Data;

[Cpp2IlInjected.Token(Token = "0x2000688")]
[CreateAssetMenu(fileName = "KingOfTheHillData", menuName = "Gang Beasts/Data/Game/King of the Hill Data", order = 1)]
public class KingOfTheHillData : ScriptableObject, IDataRegister
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400218F")]
	[SerializeField]
	private GameObject _hillObject;

	[Cpp2IlInjected.Token(Token = "0x170003E4")]
	public GameObject Hill
	{
		[Cpp2IlInjected.Token(Token = "0x6002752")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002753")]
	[Cpp2IlInjected.Address(RVA = "0x6090A0", Offset = "0x6080A0", VA = "0x1806090A0", Slot = "4")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002754")]
	[Cpp2IlInjected.Address(RVA = "0x6091C0", Offset = "0x6081C0", VA = "0x1806091C0", Slot = "5")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002755")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public KingOfTheHillData()
	{
	}
}
