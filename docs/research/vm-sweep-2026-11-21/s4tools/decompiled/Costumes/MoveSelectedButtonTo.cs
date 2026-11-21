using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004B4")]
public class MoveSelectedButtonTo : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20004B6")]
	[CompilerGenerated]
	private sealed class _003CMoveTo_003Ed__22 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40018AD")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40018AE")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40018AF")]
		public GameObject go;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40018B0")]
		public MoveSelectedButtonTo _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40018B1")]
		private RectTransform _003Crt_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700022A")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A76")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700022B")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A78")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001A73")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CMoveTo_003Ed__22(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A74")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A75")]
		[Cpp2IlInjected.Address(RVA = "0x4E8F80", Offset = "0x4E7F80", VA = "0x1804E8F80", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001A77")]
		[Cpp2IlInjected.Address(RVA = "0x4E97E0", Offset = "0x4E87E0", VA = "0x1804E97E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400189D")]
	public GameObject ButtonsList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400189E")]
	public float Speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400189F")]
	public RectTransform RectT;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40018A0")]
	public RectTransform Mask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40018A1")]
	public float UpDownTolerance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40018A2")]
	public TextMeshProUGUI Up;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40018A3")]
	public TextMeshProUGUI Down;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40018A4")]
	public Button BackButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40018A5")]
	public Button UpExit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40018A6")]
	public Button DownExit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40018A7")]
	private List<Button> _buttonList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40018A8")]
	private int _lastSelectedButtonIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40018A9")]
	private Color _upOrigColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40018AA")]
	private Color _downOrigColor;

	[Cpp2IlInjected.Token(Token = "0x6001A63")]
	[Cpp2IlInjected.Address(RVA = "0x4E7D80", Offset = "0x4E6D80", VA = "0x1804E7D80")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A64")]
	[Cpp2IlInjected.Address(RVA = "0x4E7E40", Offset = "0x4E6E40", VA = "0x1804E7E40")]
	public void ActivateButtonsList([Optional] List<Button> buttonsList)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A65")]
	[Cpp2IlInjected.Address(RVA = "0x4E7F20", Offset = "0x4E6F20", VA = "0x1804E7F20")]
	public void UpdateButtonsList(List<Button> buttonsList)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A66")]
	[Cpp2IlInjected.Address(RVA = "0x4E7F50", Offset = "0x4E6F50", VA = "0x1804E7F50")]
	public void DeactivateButtonsList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A67")]
	[Cpp2IlInjected.Address(RVA = "0x4E7FB0", Offset = "0x4E6FB0", VA = "0x1804E7FB0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A68")]
	[Cpp2IlInjected.Address(RVA = "0x4E80A0", Offset = "0x4E70A0", VA = "0x1804E80A0")]
	public void AddButtonEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A69")]
	[Cpp2IlInjected.Address(RVA = "0x4E8390", Offset = "0x4E7390", VA = "0x1804E8390")]
	public void StartingButton(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6A")]
	[Cpp2IlInjected.Address(RVA = "0x4E8400", Offset = "0x4E7400", VA = "0x1804E8400")]
	public void ButtonSelected(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6B")]
	[Cpp2IlInjected.Address(RVA = "0x4E8520", Offset = "0x4E7520", VA = "0x1804E8520")]
	[IteratorStateMachine(typeof(_003CMoveTo_003Ed__22))]
	private IEnumerator MoveTo(GameObject go)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6C")]
	[Cpp2IlInjected.Address(RVA = "0x4E8580", Offset = "0x4E7580", VA = "0x1804E8580")]
	public void SelectNextButton(bool down)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6D")]
	[Cpp2IlInjected.Address(RVA = "0x4E8710", Offset = "0x4E7710", VA = "0x1804E8710")]
	public void SelectLastButton()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6E")]
	[Cpp2IlInjected.Address(RVA = "0x4E8840", Offset = "0x4E7840", VA = "0x1804E8840")]
	private void GetButtonIndex(Button button)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A6F")]
	[Cpp2IlInjected.Address(RVA = "0x4E8A60", Offset = "0x4E7A60", VA = "0x1804E8A60")]
	private void UpdateButtonNavigation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A70")]
	[Cpp2IlInjected.Address(RVA = "0x4E8DA0", Offset = "0x4E7DA0", VA = "0x1804E8DA0")]
	public MoveSelectedButtonTo()
	{
	}
}
