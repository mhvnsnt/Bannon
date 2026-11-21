using CS.CorePlatform.Utils.Data;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.UI.Beasts;

namespace GB.Platform.Lobby.Utils;

[Cpp2IlInjected.Token(Token = "0x2000584")]
public class BeastInfo
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001CC2")]
	private int _controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001CC3")]
	private BeastUtils.PlayerState _state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001CC4")]
	private int _team;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001CC5")]
	private int _colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001CC6")]
	private Actor.Voice _voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001CC7")]
	private CostumeSaveEntry _costume;

	[Cpp2IlInjected.Token(Token = "0x170002EA")]
	public int ControllerID
	{
		[Cpp2IlInjected.Token(Token = "0x60020B0")]
		[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002EB")]
	public BeastUtils.PlayerState State
	{
		[Cpp2IlInjected.Token(Token = "0x60020B2")]
		[Cpp2IlInjected.Address(RVA = "0x59AE70", Offset = "0x599E70", VA = "0x18059AE70")]
		get
		{
			return default(BeastUtils.PlayerState);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002EC")]
	public int Team
	{
		[Cpp2IlInjected.Token(Token = "0x60020B4")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002ED")]
	public int Colour
	{
		[Cpp2IlInjected.Token(Token = "0x60020B6")]
		[Cpp2IlInjected.Address(RVA = "0x566E40", Offset = "0x565E40", VA = "0x180566E40")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002EE")]
	public Actor.Voice Voice
	{
		[Cpp2IlInjected.Token(Token = "0x60020B8")]
		[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50")]
		get
		{
			return default(Actor.Voice);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002EF")]
	public CostumeSaveEntry Costume
	{
		[Cpp2IlInjected.Token(Token = "0x60020BA")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020AF")]
	[Cpp2IlInjected.Address(RVA = "0x59ADB0", Offset = "0x599DB0", VA = "0x18059ADB0")]
	public bool Copy(BeastInfo data)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020B1")]
	[Cpp2IlInjected.Address(RVA = "0x59AE60", Offset = "0x599E60", VA = "0x18059AE60")]
	public bool SetControllerID(int value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020B3")]
	[Cpp2IlInjected.Address(RVA = "0x59AE80", Offset = "0x599E80", VA = "0x18059AE80")]
	public bool SetState(BeastUtils.PlayerState value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020B5")]
	[Cpp2IlInjected.Address(RVA = "0x59AE90", Offset = "0x599E90", VA = "0x18059AE90")]
	public bool SetTeam(int value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020B7")]
	[Cpp2IlInjected.Address(RVA = "0x59AEA0", Offset = "0x599EA0", VA = "0x18059AEA0")]
	public bool SetColour(int value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020B9")]
	[Cpp2IlInjected.Address(RVA = "0x59AEB0", Offset = "0x599EB0", VA = "0x18059AEB0")]
	public bool SetVoice(Actor.Voice value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020BB")]
	[Cpp2IlInjected.Address(RVA = "0x59AEC0", Offset = "0x599EC0", VA = "0x18059AEC0")]
	public bool SetCostume(CostumeSaveEntry value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020BC")]
	[Cpp2IlInjected.Address(RVA = "0x59AED0", Offset = "0x599ED0", VA = "0x18059AED0")]
	public bool SetBeastInfo(int controllerID, BeastUtils.PlayerState state, int team, int colour, Actor.Voice voice, CostumeSaveEntry costume)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020BD")]
	[Cpp2IlInjected.Address(RVA = "0x59AF50", Offset = "0x599F50", VA = "0x18059AF50")]
	public void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020BE")]
	[Cpp2IlInjected.Address(RVA = "0x59B0F0", Offset = "0x59A0F0", VA = "0x18059B0F0")]
	public bool Deserialize(DataReader reader)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020BF")]
	[Cpp2IlInjected.Address(RVA = "0x59B320", Offset = "0x59A320", VA = "0x18059B320")]
	public BeastInfo()
	{
	}
}
