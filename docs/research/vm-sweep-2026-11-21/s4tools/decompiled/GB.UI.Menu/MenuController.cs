using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200072B")]
public class MenuController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024B8")]
	[SerializeField]
	private bool _startOnDefault;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024B9")]
	[SerializeField]
	protected BaseMenuScreen defaultScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40024BA")]
	[SerializeField]
	protected BaseMenuScreen[] allMenuScreens;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40024BB")]
	protected BaseMenuScreen currentScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40024BC")]
	private EventSystem _eventSystemRef;

	[NonSerialized]
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40024BD")]
	protected List<BaseMenuScreen> _activeQueue;

	[Cpp2IlInjected.Token(Token = "0x17000479")]
	public EventSystem EventSystemRef
	{
		[Cpp2IlInjected.Token(Token = "0x6002BBB")]
		[Cpp2IlInjected.Address(RVA = "0x65B7C0", Offset = "0x65A7C0", VA = "0x18065B7C0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002BBC")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002BBD")]
	[Cpp2IlInjected.Address(RVA = "0x65B8E0", Offset = "0x65A8E0", VA = "0x18065B8E0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BBE")]
	[Cpp2IlInjected.Address(RVA = "0x65B9E0", Offset = "0x65A9E0", VA = "0x18065B9E0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BBF")]
	[Cpp2IlInjected.Address(RVA = "0x385230", Offset = "0x384230", VA = "0x180385230")]
	public void SetMenuScreens(BaseMenuScreen[] screens)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC0")]
	[Cpp2IlInjected.Address(RVA = "0x65BB10", Offset = "0x65AB10", VA = "0x18065BB10")]
	public void ChangeActiveScreen(List<BaseMenuScreen> newQueue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC1")]
	[Cpp2IlInjected.Address(RVA = "0x65BBC0", Offset = "0x65ABC0", VA = "0x18065BBC0")]
	public void ChangeActiveScreen(BaseMenuScreen screen)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC2")]
	[Cpp2IlInjected.Address(RVA = "0x65BCB0", Offset = "0x65ACB0", VA = "0x18065BCB0")]
	public void PushScreen(BaseMenuScreen screen)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC3")]
	[Cpp2IlInjected.Address(RVA = "0x65BE00", Offset = "0x65AE00", VA = "0x18065BE00")]
	public void PopScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC4")]
	[Cpp2IlInjected.Address(RVA = "0x65BF60", Offset = "0x65AF60", VA = "0x18065BF60")]
	public void ClearScreens()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC5")]
	[Cpp2IlInjected.Address(RVA = "0x65BFD0", Offset = "0x65AFD0", VA = "0x18065BFD0")]
	public void ReturnTo(BaseMenuScreen screen)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC6")]
	[Cpp2IlInjected.Address(RVA = "0x65C180", Offset = "0x65B180", VA = "0x18065C180")]
	public void SelectActiveScreenButton(bool lastSelection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC7")]
	[Cpp2IlInjected.Address(RVA = "0x65C290", Offset = "0x65B290", VA = "0x18065C290")]
	public void UpdateLastSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC8")]
	[Cpp2IlInjected.Address(RVA = "0x65C390", Offset = "0x65B390", VA = "0x18065C390")]
	public void SetActiveSelection(Selectable select)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BC9")]
	[Cpp2IlInjected.Address(RVA = "0x65C4A0", Offset = "0x65B4A0", VA = "0x18065C4A0")]
	public void Deselect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BCA")]
	[Cpp2IlInjected.Address(RVA = "0x65C5A0", Offset = "0x65B5A0", VA = "0x18065C5A0")]
	protected void ActivateScreen(BaseMenuScreen screen, bool lastSelect = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BCB")]
	[Cpp2IlInjected.Address(RVA = "0x65C600", Offset = "0x65B600", VA = "0x18065C600")]
	protected void DeactivateScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BCC")]
	[Cpp2IlInjected.Address(RVA = "0x65C710", Offset = "0x65B710", VA = "0x18065C710")]
	public MenuController()
	{
	}
}
