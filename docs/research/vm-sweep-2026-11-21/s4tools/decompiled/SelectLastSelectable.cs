using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200015B")]
public class SelectLastSelectable : MonoBehaviour, IMenuActivate
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000576")]
	public Selectable DefaultSelectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000577")]
	public Selectable DefaultCancel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000578")]
	public MoveDirection DefaultSearchDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000579")]
	public List<Selectable> SelectableList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400057A")]
	private Selectable _lastSelected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400057B")]
	public bool GenerateChildrenOnAwake;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x400057C")]
	public bool OnlyGenerateActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x400057D")]
	public bool SetMovementOnGenerate;

	[Cpp2IlInjected.Token(Token = "0x6000733")]
	[Cpp2IlInjected.Address(RVA = "0x6BABB0", Offset = "0x6B9BB0", VA = "0x1806BABB0")]
	public bool PartOfMenu(GameObject item)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000734")]
	[Cpp2IlInjected.Address(RVA = "0x6BAE00", Offset = "0x6B9E00", VA = "0x1806BAE00")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000735")]
	[Cpp2IlInjected.Address(RVA = "0x6BB0C0", Offset = "0x6BA0C0", VA = "0x1806BB0C0")]
	public void GenerateSelectableList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000736")]
	[Cpp2IlInjected.Address(RVA = "0x6BB3E0", Offset = "0x6BA3E0", VA = "0x1806BB3E0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000737")]
	[Cpp2IlInjected.Address(RVA = "0x6BB860", Offset = "0x6BA860", VA = "0x1806BB860", Slot = "4")]
	public void ActivateMenu(bool defaultSelection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000738")]
	[Cpp2IlInjected.Address(RVA = "0x6BB940", Offset = "0x6BA940", VA = "0x1806BB940")]
	public void SelectDefault()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000739")]
	[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
	public void Set(Selectable selectable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600073A")]
	[Cpp2IlInjected.Address(RVA = "0x6BBC00", Offset = "0x6BAC00", VA = "0x1806BBC00")]
	public void Select()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600073B")]
	[Cpp2IlInjected.Address(RVA = "0x6BBE20", Offset = "0x6BAE20", VA = "0x1806BBE20")]
	public bool CheckSelectableStatus(Selectable selectable)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600073C")]
	[Cpp2IlInjected.Address(RVA = "0x6BC010", Offset = "0x6BB010", VA = "0x1806BC010")]
	public Selectable FindNextActiveSelectable(Selectable selectable, MoveDirection moveDirection = MoveDirection.Down, [Optional] Selectable originalSelectable, bool isFirstCall = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600073D")]
	[Cpp2IlInjected.Address(RVA = "0x6BC430", Offset = "0x6BB430", VA = "0x1806BC430")]
	public Selectable TryGetSelectableEachDir(Selectable selectable)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600073E")]
	[Cpp2IlInjected.Address(RVA = "0x6BC860", Offset = "0x6BB860", VA = "0x1806BC860")]
	public Selectable GetSelectableFormMoveDir(Selectable selectable, MoveDirection moveDirection)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600073F")]
	[Cpp2IlInjected.Address(RVA = "0x6BC9C0", Offset = "0x6BB9C0", VA = "0x1806BC9C0")]
	public SelectLastSelectable()
	{
	}
}
