using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;

namespace GB.Platform.Lobby.Utils;

[Cpp2IlInjected.Token(Token = "0x2000583")]
public class ConnectionState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001CBE")]
	private BaseUserInfo _userInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CBF")]
	private bool[] _allowed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001CC0")]
	private string[] _name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001CC1")]
	private OnlineID[] _id;

	[Cpp2IlInjected.Token(Token = "0x170002E6")]
	public BaseUserInfo UserInfo
	{
		[Cpp2IlInjected.Token(Token = "0x60020A4")]
		[Cpp2IlInjected.Address(RVA = "0x573300", Offset = "0x572300", VA = "0x180573300")]
		get
		{
			return default(BaseUserInfo);
		}
		[Cpp2IlInjected.Token(Token = "0x60020A3")]
		[Cpp2IlInjected.Address(RVA = "0x59A430", Offset = "0x599430", VA = "0x18059A430")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002E7")]
	public bool[] Allowed
	{
		[Cpp2IlInjected.Token(Token = "0x60020A5")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002E8")]
	public string[] Name
	{
		[Cpp2IlInjected.Token(Token = "0x60020A6")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002E9")]
	public OnlineID[] ID
	{
		[Cpp2IlInjected.Token(Token = "0x60020A7")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60020A8")]
	[Cpp2IlInjected.Address(RVA = "0x59A4F0", Offset = "0x5994F0", VA = "0x18059A4F0", Slot = "4")]
	public virtual bool SetSize(int size)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020A9")]
	[Cpp2IlInjected.Address(RVA = "0x59A610", Offset = "0x599610", VA = "0x18059A610")]
	public bool SetAllowed(int index, bool value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020AA")]
	[Cpp2IlInjected.Address(RVA = "0x59A660", Offset = "0x599660", VA = "0x18059A660")]
	public bool SetName(int index, string value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020AB")]
	[Cpp2IlInjected.Address(RVA = "0x59A760", Offset = "0x599760", VA = "0x18059A760")]
	public bool SetID(int index, OnlineID value)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020AC")]
	[Cpp2IlInjected.Address(RVA = "0x59A8B0", Offset = "0x5998B0", VA = "0x18059A8B0", Slot = "5")]
	public virtual void Serialize(DataWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020AD")]
	[Cpp2IlInjected.Address(RVA = "0x59ABA0", Offset = "0x599BA0", VA = "0x18059ABA0", Slot = "6")]
	public virtual bool Deserialize(DataReader reader)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60020AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ConnectionState()
	{
	}
}
