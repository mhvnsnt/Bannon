using Costumes;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

[Cpp2IlInjected.Token(Token = "0x2000030")]
public class SaveSelctionArrows : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000BC")]
	public SaveSelection SaveSelection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000BD")]
	public ControllerButtons ControllerButtons;

	[Cpp2IlInjected.Token(Token = "0x6000104")]
	[Cpp2IlInjected.Address(RVA = "0x3CDE80", Offset = "0x3CCE80", VA = "0x1803CDE80")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000105")]
	[Cpp2IlInjected.Address(RVA = "0x3CDF10", Offset = "0x3CCF10", VA = "0x1803CDF10")]
	private void OnControllerButtonsChange(MoveDirection dir)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000106")]
	[Cpp2IlInjected.Address(RVA = "0x3CDF10", Offset = "0x3CCF10", VA = "0x1803CDF10")]
	private void SelectNextSave(MoveDirection dir)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000107")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SaveSelctionArrows()
	{
	}
}
