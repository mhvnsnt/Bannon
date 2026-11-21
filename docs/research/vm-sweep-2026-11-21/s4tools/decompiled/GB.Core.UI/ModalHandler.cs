using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x2000794")]
public class ModalHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000795")]
	public delegate void OnModalDestroyed(ModalHandler modal);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026AA")]
	[SerializeField]
	protected ModalType _typeFlag;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026AB")]
	[SerializeField]
	protected TextMeshProUGUI SelfTitleReference;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026AC")]
	[SerializeField]
	protected TextMeshProUGUI SelfBodyReference;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026AD")]
	[SerializeField]
	protected Button SelfConfirmReference;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026AE")]
	public OnModalDestroyed OnDestroyDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026AF")]
	[SerializeField]
	protected bool _KillWhenOverrided;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40026B0")]
	public int DesiredEdgeOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40026B1")]
	private Selectable _lastSelectedUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40026B2")]
	protected Action totalAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40026B3")]
	public bool anyKeyDismiss;

	[Cpp2IlInjected.FieldOffset(Offset = "0x59")]
	[Cpp2IlInjected.Token(Token = "0x40026B4")]
	public bool blurOnShow;

	[Cpp2IlInjected.Token(Token = "0x170004AD")]
	public ModalType TypeFlag
	{
		[Cpp2IlInjected.Token(Token = "0x6002E6F")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(ModalType);
		}
		[Cpp2IlInjected.Token(Token = "0x6002E70")]
		[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004AE")]
	public bool KillWhenOverrided
	{
		[Cpp2IlInjected.Token(Token = "0x6002E71")]
		[Cpp2IlInjected.Address(RVA = "0x59BA00", Offset = "0x59AA00", VA = "0x18059BA00")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002E72")]
	[Cpp2IlInjected.Address(RVA = "0x6904C0", Offset = "0x68F4C0", VA = "0x1806904C0", Slot = "4")]
	public virtual void Initialise(string title, string body, string confirm, bool showModalImmedietly, params Action[] additionalConfirmActions)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E73")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E74")]
	[Cpp2IlInjected.Address(RVA = "0x6909D0", Offset = "0x68F9D0", VA = "0x1806909D0")]
	public void PresentModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E75")]
	[Cpp2IlInjected.Address(RVA = "0x690EC0", Offset = "0x68FEC0", VA = "0x180690EC0")]
	public void HideModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E76")]
	[Cpp2IlInjected.Address(RVA = "0x691260", Offset = "0x690260", VA = "0x180691260")]
	public void DestroyModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E77")]
	[Cpp2IlInjected.Address(RVA = "0x6916F0", Offset = "0x6906F0", VA = "0x1806916F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E78")]
	[Cpp2IlInjected.Address(RVA = "0x691760", Offset = "0x690760", VA = "0x180691760")]
	public void ForceSelectConfirm()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E79")]
	[Cpp2IlInjected.Address(RVA = "0x691870", Offset = "0x690870", VA = "0x180691870")]
	public void ForceConfirm()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E7A")]
	[Cpp2IlInjected.Address(RVA = "0x691980", Offset = "0x690980", VA = "0x180691980")]
	public void ChangeCompleteAction(params Action[] additionalConfirmActions)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E7B")]
	[Cpp2IlInjected.Address(RVA = "0x691BB0", Offset = "0x690BB0", VA = "0x180691BB0")]
	public void AddCompleteAction(params Action[] additionalConfirmActions)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E7C")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public ModalHandler()
	{
	}
}
