using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x200049A")]
public class CloudCodeRewiredNumber : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001810")]
	public Color SelectedColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001811")]
	public Image NumberBG;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001812")]
	public int CurrentNumber;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001813")]
	public Text NumberText;

	[Cpp2IlInjected.Token(Token = "0x60019A3")]
	[Cpp2IlInjected.Address(RVA = "0x4DCBE0", Offset = "0x4DBBE0", VA = "0x1804DCBE0")]
	[HideInInspector]
	public void SetNumber(int num)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A4")]
	[Cpp2IlInjected.Address(RVA = "0x4DCC30", Offset = "0x4DBC30", VA = "0x1804DCC30")]
	public void Increment(int numDelta)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A5")]
	[Cpp2IlInjected.Address(RVA = "0x4DCC90", Offset = "0x4DBC90", VA = "0x1804DCC90")]
	public void SetSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A6")]
	[Cpp2IlInjected.Address(RVA = "0x4DCCD0", Offset = "0x4DBCD0", VA = "0x1804DCCD0")]
	public void ClearSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CloudCodeRewiredNumber()
	{
	}
}
