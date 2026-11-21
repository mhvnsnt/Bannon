using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000767")]
public class UISafeZoneScaler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025FB")]
	[SerializeField]
	private RectTransform _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025FC")]
	[SerializeField]
	private RectTransform _parent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025FD")]
	[SerializeField]
	private Vector2 _targetSize;

	[Cpp2IlInjected.Token(Token = "0x6002D37")]
	[Cpp2IlInjected.Address(RVA = "0x67A4E0", Offset = "0x6794E0", VA = "0x18067A4E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D38")]
	[Cpp2IlInjected.Address(RVA = "0x67A7B0", Offset = "0x6797B0", VA = "0x18067A7B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D39")]
	[Cpp2IlInjected.Address(RVA = "0x67A830", Offset = "0x679830", VA = "0x18067A830")]
	private void PlatformEvents_OnPlatformGamePauseEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D3A")]
	[Cpp2IlInjected.Address(RVA = "0x67A840", Offset = "0x679840", VA = "0x18067A840")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D3B")]
	[Cpp2IlInjected.Address(RVA = "0x67A850", Offset = "0x679850", VA = "0x18067A850")]
	private void OnRectTransformDimensionsChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D3C")]
	[Cpp2IlInjected.Address(RVA = "0x67AB50", Offset = "0x679B50", VA = "0x18067AB50")]
	public UISafeZoneScaler()
	{
	}
}
