using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using TMPro;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Ring;

[Cpp2IlInjected.Token(Token = "0x2000547")]
public class StageScreenRumble : StageScreenPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B7A")]
	[SerializeField]
	private GameObject _rootObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B7B")]
	[SerializeField]
	private float _showTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001B7C")]
	[SerializeField]
	private TextMeshProUGUI _timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001B7D")]
	[SerializeField]
	private TextMeshProUGUI _players;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B7E")]
	[SerializeField]
	private Transform[] _cameraPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B7F")]
	[SerializeField]
	private float _cameraChangePointMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001B80")]
	[SerializeField]
	private float _cameraChangePointMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001B81")]
	private float _cameraTime;

	[Cpp2IlInjected.Token(Token = "0x6001E62")]
	[Cpp2IlInjected.Address(RVA = "0x565270", Offset = "0x564270", VA = "0x180565270", Slot = "4")]
	public override void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E63")]
	[Cpp2IlInjected.Address(RVA = "0x565390", Offset = "0x564390", VA = "0x180565390", Slot = "8")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E64")]
	[Cpp2IlInjected.Address(RVA = "0x5654B0", Offset = "0x5644B0", VA = "0x1805654B0", Slot = "5")]
	public override void OnFocusGained()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E65")]
	[Cpp2IlInjected.Address(RVA = "0x565530", Offset = "0x564530", VA = "0x180565530", Slot = "6")]
	public override void OnFocusLossed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E66")]
	[Cpp2IlInjected.Address(RVA = "0x565590", Offset = "0x564590", VA = "0x180565590", Slot = "7")]
	public override void UpdateActive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E67")]
	[Cpp2IlInjected.Address(RVA = "0x565610", Offset = "0x564610", VA = "0x180565610")]
	public void ChangeCamera()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E68")]
	[Cpp2IlInjected.Address(RVA = "0x565940", Offset = "0x564940", VA = "0x180565940")]
	private void SpawnTimeLeft(NetInt message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E69")]
	[Cpp2IlInjected.Address(RVA = "0x565A90", Offset = "0x564A90", VA = "0x180565A90")]
	private void TotalChanged(NetByteArray message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E6A")]
	[Cpp2IlInjected.Address(RVA = "0x565C00", Offset = "0x564C00", VA = "0x180565C00")]
	public StageScreenRumble()
	{
	}
}
