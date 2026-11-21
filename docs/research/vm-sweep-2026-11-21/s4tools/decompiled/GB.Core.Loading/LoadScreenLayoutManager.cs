using System;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Localization.Components;
using UnityEngine.UI;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007BF")]
public class LoadScreenLayoutManager : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007C0")]
	public struct ImageCarrier
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400277B")]
		public LayoutElement sizer;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400277C")]
		public RawImage image;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002778")]
	[SerializeField]
	public LocalizeStringEvent[] textFields;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002779")]
	private TextMeshProUGUI[] textMeshes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400277A")]
	[SerializeField]
	public ImageCarrier[] imageFields;

	[Cpp2IlInjected.Token(Token = "0x6002F6E")]
	[Cpp2IlInjected.Address(RVA = "0x6C6A50", Offset = "0x6C5A50", VA = "0x1806C6A50")]
	public void ClearLayout()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F6F")]
	[Cpp2IlInjected.Address(RVA = "0x6C6D30", Offset = "0x6C5D30", VA = "0x1806C6D30")]
	public bool ApplyText(int point, string text)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002F70")]
	[Cpp2IlInjected.Address(RVA = "0x6C6FE0", Offset = "0x6C5FE0", VA = "0x1806C6FE0")]
	public bool ApplyTexture(int point, Texture texture)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002F71")]
	[Cpp2IlInjected.Address(RVA = "0x6C74B0", Offset = "0x6C64B0", VA = "0x1806C74B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F72")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LoadScreenLayoutManager()
	{
	}
}
