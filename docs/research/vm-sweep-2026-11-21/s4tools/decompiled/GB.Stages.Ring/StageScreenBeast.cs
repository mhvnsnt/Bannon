using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using TMPro;
using UnityEngine;

namespace GB.Stages.Ring;

[Cpp2IlInjected.Token(Token = "0x2000543")]
public class StageScreenBeast : StageScreenPart, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B69")]
	[SerializeField]
	private GameObject _rootObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B6A")]
	[SerializeField]
	private TextMeshProUGUI _nameBox;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001B6B")]
	[SerializeField]
	private Transform[] _cameraPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001B6C")]
	private Actor _target;

	[Cpp2IlInjected.Token(Token = "0x6001E46")]
	[Cpp2IlInjected.Address(RVA = "0x563B20", Offset = "0x562B20", VA = "0x180563B20", Slot = "9")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E47")]
	[Cpp2IlInjected.Address(RVA = "0x563CB0", Offset = "0x562CB0", VA = "0x180563CB0", Slot = "5")]
	public override void OnFocusGained()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E48")]
	[Cpp2IlInjected.Address(RVA = "0x563F80", Offset = "0x562F80", VA = "0x180563F80", Slot = "6")]
	public override void OnFocusLossed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E49")]
	[Cpp2IlInjected.Address(RVA = "0x564090", Offset = "0x563090", VA = "0x180564090", Slot = "7")]
	public override void UpdateActive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E4A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public StageScreenBeast()
	{
	}
}
