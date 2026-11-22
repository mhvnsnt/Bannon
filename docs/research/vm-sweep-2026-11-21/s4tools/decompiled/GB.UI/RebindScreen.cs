using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Input;
using GB.UI.Utils.Settings;
using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006C7")]
public class RebindScreen : OptionsMenu
{
	[Cpp2IlInjected.Token(Token = "0x20006C8")]
	public struct MappingDisplayNameEntry
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002284")]
		public string deviceLayout;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002285")]
		public string controlPath;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002286")]
		public string displayString;

		[Cpp2IlInjected.Token(Token = "0x60028CD")]
		[Cpp2IlInjected.Address(RVA = "0x61E690", Offset = "0x61D690", VA = "0x18061E690")]
		public MappingDisplayNameEntry(string inLayout, string inPath, string inDisplayString)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20006C9")]
	public delegate void InputBindAction(string actionName);

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400227E")]
	private List<MappingDisplayNameEntry> m_MappingDisplayNameCorrections;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400227F")]
	[SerializeField]
	private RemappingMenuManager RemapRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002280")]
	[SerializeField]
	private Button RebindAllRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002281")]
	[SerializeField]
	private RebindTupleHolder TupleHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002282")]
	private int playerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002283")]
	private string _initActionOverridesJson;

	[Cpp2IlInjected.Token(Token = "0x17000435")]
	public int PlayerID
	{
		[Cpp2IlInjected.Token(Token = "0x60028BB")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028BC")]
	[Cpp2IlInjected.Address(RVA = "0x61C500", Offset = "0x61B500", VA = "0x18061C500")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028BD")]
	[Cpp2IlInjected.Address(RVA = "0x61C860", Offset = "0x61B860", VA = "0x18061C860")]
	public void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028BE")]
	[Cpp2IlInjected.Address(RVA = "0x61CAB0", Offset = "0x61BAB0", VA = "0x18061CAB0")]
	public void RegenList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028BF")]
	[Cpp2IlInjected.Address(RVA = "0x61CAD0", Offset = "0x61BAD0", VA = "0x18061CAD0")]
	private void AddNewListings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C0")]
	[Cpp2IlInjected.Address(RVA = "0x61D060", Offset = "0x61C060", VA = "0x18061D060")]
	private string GetActionBindingDisplayString([In] InputAction action, [In] RemappingMenuManager.ActionToStringEntry entry, int bindingIndex)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028C1")]
	[Cpp2IlInjected.Address(RVA = "0x61D530", Offset = "0x61C530", VA = "0x18061D530")]
	private void RebindAnAction(string actionName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C2")]
	[Cpp2IlInjected.Address(RVA = "0x61DCC0", Offset = "0x61CCC0", VA = "0x18061DCC0")]
	public void OnRebindComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C3")]
	[Cpp2IlInjected.Address(RVA = "0x3D30F0", Offset = "0x3D20F0", VA = "0x1803D30F0")]
	public void OnRebindCancelled()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C4")]
	[Cpp2IlInjected.Address(RVA = "0x61DDD0", Offset = "0x61CDD0", VA = "0x18061DDD0")]
	private void ClearOldListings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C5")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C6")]
	[Cpp2IlInjected.Address(RVA = "0x61E240", Offset = "0x61D240", VA = "0x18061E240", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C7")]
	[Cpp2IlInjected.Address(RVA = "0x61E2B0", Offset = "0x61D2B0", VA = "0x18061E2B0", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028C8")]
	[Cpp2IlInjected.Address(RVA = "0x61E340", Offset = "0x61D340", VA = "0x18061E340", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60028C9")]
	[Cpp2IlInjected.Address(RVA = "0x61E3B0", Offset = "0x61D3B0", VA = "0x18061E3B0")]
	private GangBeastsInputControls GetUserActions()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028CA")]
	[Cpp2IlInjected.Address(RVA = "0x61E4B0", Offset = "0x61D4B0", VA = "0x18061E4B0")]
	public RebindScreen()
	{
	}
}
