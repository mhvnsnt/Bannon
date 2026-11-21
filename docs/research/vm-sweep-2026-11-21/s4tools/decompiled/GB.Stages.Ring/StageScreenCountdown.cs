using CoreNet.Objects;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Ring;

[Cpp2IlInjected.Token(Token = "0x2000544")]
public class StageScreenCountdown : StageScreenPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B6D")]
	[SerializeField]
	private GameObject _rootObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B6E")]
	[SerializeField]
	private int _showTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001B6F")]
	[SerializeField]
	private TextMeshProUGUI _text;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001B70")]
	[SerializeField]
	private Transform _timeScaler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B71")]
	[SerializeField]
	private Transform _cameraPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B72")]
	private Vector3 _startScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001B73")]
	private Coroutine _countDown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001B74")]
	private float _displayScale;

	[Cpp2IlInjected.Token(Token = "0x6001E4B")]
	[Cpp2IlInjected.Address(RVA = "0x564210", Offset = "0x563210", VA = "0x180564210", Slot = "4")]
	public override void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E4C")]
	[Cpp2IlInjected.Address(RVA = "0x564340", Offset = "0x563340", VA = "0x180564340", Slot = "8")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E4D")]
	[Cpp2IlInjected.Address(RVA = "0x5643F0", Offset = "0x5633F0", VA = "0x1805643F0")]
	private void SpawnTimeLeft(NetInt message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E4E")]
	[Cpp2IlInjected.Address(RVA = "0x564560", Offset = "0x563560", VA = "0x180564560", Slot = "5")]
	public override void OnFocusGained()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E4F")]
	[Cpp2IlInjected.Address(RVA = "0x564900", Offset = "0x563900", VA = "0x180564900", Slot = "6")]
	public override void OnFocusLossed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E50")]
	[Cpp2IlInjected.Address(RVA = "0x564990", Offset = "0x563990", VA = "0x180564990")]
	private void DisplayTime(int show)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E51")]
	[Cpp2IlInjected.Address(RVA = "0x564AF0", Offset = "0x563AF0", VA = "0x180564AF0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E52")]
	[Cpp2IlInjected.Address(RVA = "0x564C90", Offset = "0x563C90", VA = "0x180564C90")]
	public StageScreenCountdown()
	{
	}
}
