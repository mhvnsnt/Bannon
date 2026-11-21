using System;
using Cpp2IlInjected;

namespace GB.Menu;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005AA")]
public enum InputMapActions
{
	[Cpp2IlInjected.Token(Token = "0x4001D67")]
	Accept,
	[Cpp2IlInjected.Token(Token = "0x4001D68")]
	Cancel,
	[Cpp2IlInjected.Token(Token = "0x4001D69")]
	Toggle_Public_Private,
	[Cpp2IlInjected.Token(Token = "0x4001D6A")]
	Change_Costume_Colour,
	[Cpp2IlInjected.Token(Token = "0x4001D6B")]
	Invite_Friend,
	[Cpp2IlInjected.Token(Token = "0x4001D6C")]
	Change_Gang,
	[Cpp2IlInjected.Token(Token = "0x4001D6D")]
	Change_Costume_Piece_Tint,
	[Cpp2IlInjected.Token(Token = "0x4001D6E")]
	Rotate_Beast,
	[Cpp2IlInjected.Token(Token = "0x4001D6F")]
	Change_Costume_Piece_Reset,
	[Cpp2IlInjected.Token(Token = "0x4001D70")]
	Change_Main_User,
	[Cpp2IlInjected.Token(Token = "0x4001D71")]
	System_Option_A,
	[Cpp2IlInjected.Token(Token = "0x4001D72")]
	System_Option_B,
	[Cpp2IlInjected.Token(Token = "0x4001D73")]
	Kick_Beast,
	[Cpp2IlInjected.Token(Token = "0x4001D74")]
	Mute_Beast,
	[Cpp2IlInjected.Token(Token = "0x4001D75")]
	Change_Controllers
}
