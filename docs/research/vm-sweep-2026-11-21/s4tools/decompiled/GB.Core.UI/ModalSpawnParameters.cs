using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x200079E")]
public class ModalSpawnParameters
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40026C8")]
	public string TitleText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026C9")]
	public string BodyText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026CA")]
	public string ConfirmText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026CB")]
	public GameObject ModalPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026CC")]
	public Transform DesiredParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026CD")]
	public bool allowAnyKeyDismiss;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40026CE")]
	public ModalType typeFlag;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026CF")]
	public List<object> StartupActionParameters;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40026D0")]
	public Action[] ConfirmActions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40026D1")]
	public bool showBlur;

	[Cpp2IlInjected.Token(Token = "0x6002EA5")]
	[Cpp2IlInjected.Address(RVA = "0x693C40", Offset = "0x692C40", VA = "0x180693C40")]
	public ModalSpawnParameters(string title, string body, string confirm)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EA6")]
	[Cpp2IlInjected.Address(RVA = "0x693CC0", Offset = "0x692CC0", VA = "0x180693CC0")]
	public ModalSpawnParameters(string title, string body, string confirm, [Optional] List<object> startupParameters, params Action[] additionalConfirmActions)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EA7")]
	[Cpp2IlInjected.Address(RVA = "0x693D50", Offset = "0x692D50", VA = "0x180693D50")]
	public ModalSpawnParameters(ModalType type, string title, string body, string confirm, [Optional] List<object> startupParameters, params Action[] additionalConfirmActions)
	{
	}
}
