using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;

namespace GB.Game.Data;

[Cpp2IlInjected.Token(Token = "0x2000687")]
[CreateAssetMenu(fileName = "FootballData", menuName = "Gang Beasts/Data/Game/Football Data", order = 1)]
public class FootballData : ScriptableObject, IDataRegister
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400218E")]
	[SerializeField]
	private GameObject _footballObject;

	[Cpp2IlInjected.Token(Token = "0x170003E3")]
	public GameObject Football
	{
		[Cpp2IlInjected.Token(Token = "0x600274E")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600274F")]
	[Cpp2IlInjected.Address(RVA = "0x608E60", Offset = "0x607E60", VA = "0x180608E60", Slot = "4")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002750")]
	[Cpp2IlInjected.Address(RVA = "0x608F80", Offset = "0x607F80", VA = "0x180608F80", Slot = "5")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002751")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public FootballData()
	{
	}
}
