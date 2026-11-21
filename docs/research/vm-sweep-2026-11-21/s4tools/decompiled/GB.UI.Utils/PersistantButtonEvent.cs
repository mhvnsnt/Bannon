using System;
using Cpp2IlInjected;
using GB.Menu;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000740")]
public class PersistantButtonEvent : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000741")]
	protected struct InputMap
	{
		[Cpp2IlInjected.Token(Token = "0x2000742")]
		public enum ButtonStyle
		{
			[Cpp2IlInjected.Token(Token = "0x4002512")]
			button,
			[Cpp2IlInjected.Token(Token = "0x4002513")]
			axis_pos,
			[Cpp2IlInjected.Token(Token = "0x4002514")]
			axis_neg,
			[Cpp2IlInjected.Token(Token = "0x4002515")]
			none
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400250F")]
		public string code;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002510")]
		public ButtonStyle style;

		[Cpp2IlInjected.Token(Token = "0x6002C57")]
		[Cpp2IlInjected.Address(RVA = "0x647B50", Offset = "0x646B50", VA = "0x180647B50")]
		public InputMap(string ncode, ButtonStyle nstyle)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000743")]
	private enum ListenType
	{
		[Cpp2IlInjected.Token(Token = "0x4002517")]
		All,
		[Cpp2IlInjected.Token(Token = "0x4002518")]
		UIActive,
		[Cpp2IlInjected.Token(Token = "0x4002519")]
		Main,
		[Cpp2IlInjected.Token(Token = "0x400251A")]
		BeastInactive,
		[Cpp2IlInjected.Token(Token = "0x400251B")]
		BeastDesign,
		[Cpp2IlInjected.Token(Token = "0x400251C")]
		BeastReady
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002507")]
	[SerializeField]
	private InputMapActions _buttonCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002508")]
	[SerializeField]
	private UnityEvent _onPress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002509")]
	[SerializeField]
	private string _displayName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400250A")]
	[SerializeField]
	private ListenType _listenType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400250B")]
	[SerializeField]
	protected InputMap _buttonInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400250C")]
	[SerializeField]
	private float _cooldownTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400250D")]
	private float _currentTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400250E")]
	[SerializeField]
	private bool _overrideSystem;

	[Cpp2IlInjected.Token(Token = "0x6002C51")]
	[Cpp2IlInjected.Address(RVA = "0x665E30", Offset = "0x664E30", VA = "0x180665E30")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C52")]
	[Cpp2IlInjected.Address(RVA = "0x665F70", Offset = "0x664F70", VA = "0x180665F70")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C53")]
	[Cpp2IlInjected.Address(RVA = "0x666060", Offset = "0x665060", VA = "0x180666060")]
	public void OnPress()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C54")]
	[Cpp2IlInjected.Address(RVA = "0x666080", Offset = "0x665080", VA = "0x180666080")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C55")]
	[Cpp2IlInjected.Address(RVA = "0x666540", Offset = "0x665540", VA = "0x180666540")]
	protected bool ButtonPressCheck(int player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C56")]
	[Cpp2IlInjected.Address(RVA = "0x666750", Offset = "0x665750", VA = "0x180666750")]
	public PersistantButtonEvent()
	{
	}
}
