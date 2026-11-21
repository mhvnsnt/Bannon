using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Gamemodes;
using GB.Utils;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200063F")]
public class GamemodeEnabled : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400209E")]
	[SerializeField]
	private bool _enableItems;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400209F")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private GameModeEnum _neededMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020A0")]
	[SerializeField]
	private GameObject[] _bothSides;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020A1")]
	[SerializeField]
	private GameObject[] _serverSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020A2")]
	[SerializeField]
	private GameObject[] _clientSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40020A3")]
	[SerializeField]
	private GameObject[] _clientLocalSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40020A4")]
	[SerializeField]
	private GameObject[] _clientOnlineSide;

	[Cpp2IlInjected.Token(Token = "0x6002622")]
	[Cpp2IlInjected.Address(RVA = "0x5FA4D0", Offset = "0x5F94D0", VA = "0x1805FA4D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002623")]
	[Cpp2IlInjected.Address(RVA = "0x5FA610", Offset = "0x5F9610", VA = "0x1805FA610")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002624")]
	[Cpp2IlInjected.Address(RVA = "0x5FA7C0", Offset = "0x5F97C0", VA = "0x1805FA7C0")]
	private void OnModeChange(NetString newMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002625")]
	[Cpp2IlInjected.Address(RVA = "0x5FAB80", Offset = "0x5F9B80", VA = "0x1805FAB80")]
	public GamemodeEnabled()
	{
	}
}
