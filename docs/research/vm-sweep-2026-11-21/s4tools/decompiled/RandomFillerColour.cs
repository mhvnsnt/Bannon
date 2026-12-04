using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20002D6")]
public class RandomFillerColour : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000FAB")]
	public Color[] colours;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000FAC")]
	public Image image;

	[Cpp2IlInjected.Token(Token = "0x6000EBB")]
	[Cpp2IlInjected.Address(RVA = "0x7DF340", Offset = "0x7DE340", VA = "0x1807DF340")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EBC")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RandomFillerColour()
	{
	}
}
