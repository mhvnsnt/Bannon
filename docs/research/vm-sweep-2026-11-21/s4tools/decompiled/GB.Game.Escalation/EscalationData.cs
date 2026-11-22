using System;
using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine;

namespace GB.Game.Escalation;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200065D")]
public class EscalationData : ScriptableObject
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200065E")]
	public struct EscalationSceneData
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002114")]
		public string sceneName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002115")]
		public bool enableEscalations;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002116")]
		[SerializeField]
		public GameModeEscalation[] gameModeData;

		[Cpp2IlInjected.Token(Token = "0x600269C")]
		[Cpp2IlInjected.Address(RVA = "0x600EC0", Offset = "0x5FFEC0", VA = "0x180600EC0")]
		public void Init(string sceneName)
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200065F")]
	public struct GameModeEscalation
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002117")]
		public GameModeEnum gamemode;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002118")]
		public int escalationDuration;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002119")]
		public bool enableMinorEscalations;

		[Cpp2IlInjected.FieldOffset(Offset = "0x9")]
		[Cpp2IlInjected.Token(Token = "0x400211A")]
		public bool enableMajorEscalations;

		[Cpp2IlInjected.FieldOffset(Offset = "0xA")]
		[Cpp2IlInjected.Token(Token = "0x400211B")]
		public bool enableFinalEscalations;

		[Cpp2IlInjected.FieldOffset(Offset = "0xB")]
		[Cpp2IlInjected.Token(Token = "0x400211C")]
		public bool enableEscalateOnPlayerDeath;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002113")]
	[SerializeField]
	public EscalationSceneData sceneData;

	[Cpp2IlInjected.Token(Token = "0x600269B")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public EscalationData()
	{
	}
}
