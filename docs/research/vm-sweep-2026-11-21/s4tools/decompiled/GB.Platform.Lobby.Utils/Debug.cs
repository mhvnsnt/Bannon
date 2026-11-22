using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Lobby.Utils;

[Cpp2IlInjected.Token(Token = "0x2000580")]
public static class Debug
{
	[Cpp2IlInjected.Token(Token = "0x2000581")]
	public static class GUIAreas
	{
		[Cpp2IlInjected.Token(Token = "0x4001CB2")]
		private static float areaWidth;

		[Cpp2IlInjected.Token(Token = "0x4001CB3")]
		private static float areaHeight;

		[Cpp2IlInjected.Token(Token = "0x4001CB4")]
		private static float xOffsetter;

		[Cpp2IlInjected.Token(Token = "0x4001CB5")]
		private static float yOffsetter;

		[Cpp2IlInjected.Token(Token = "0x4001CB6")]
		public static readonly Rect OnlineBeastTracker;

		[Cpp2IlInjected.Token(Token = "0x4001CB7")]
		public static readonly Rect LocalBeastTracker;

		[Cpp2IlInjected.Token(Token = "0x4001CB8")]
		public static readonly Rect LocalAccountManager;

		[Cpp2IlInjected.Token(Token = "0x4001CB9")]
		public static readonly Rect LobbyState;

		[Cpp2IlInjected.Token(Token = "0x4001CBA")]
		public static readonly Rect LobbyPostBox;

		[Cpp2IlInjected.Token(Token = "0x4001CBB")]
		public static readonly Rect LobbyPlayerManager;

		[Cpp2IlInjected.Token(Token = "0x4001CBC")]
		public static readonly Rect LobbyConnections;

		[Cpp2IlInjected.Token(Token = "0x4001CBD")]
		public static readonly Rect LobbyColours;
	}

	[Cpp2IlInjected.Token(Token = "0x170002E5")]
	public static bool IsDebug
	{
		[Cpp2IlInjected.Token(Token = "0x600209D")]
		[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600209E")]
	[Cpp2IlInjected.Address(RVA = "0x599D50", Offset = "0x598D50", VA = "0x180599D50")]
	public static void LogError(string message, params object[] args)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600209F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void LogWarning(string message, params object[] args)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60020A0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void LogInfo(string message, params object[] args)
	{
	}
}
