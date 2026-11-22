using System;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;

namespace GB.UI.Online;

[Cpp2IlInjected.Token(Token = "0x2000715")]
public class ConnectionStateUI : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000716")]
	private struct PingLevels
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002418")]
		public float over;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002419")]
		public Color colour;

		[Cpp2IlInjected.Token(Token = "0x6002B29")]
		[Cpp2IlInjected.Address(RVA = "0x64E910", Offset = "0x64D910", VA = "0x18064E910")]
		public PingLevels(float _over, Color _colour)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400240F")]
	private int _showLogic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002410")]
	private bool _shown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002411")]
	private float connectionMean;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002412")]
	private float _heat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002413")]
	[SerializeField]
	private float _highHeatMarker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002414")]
	[SerializeField]
	private GameObject _uiHolder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002415")]
	[SerializeField]
	private PingLevels[] _pingLevels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002416")]
	[SerializeField]
	public TextMeshProUGUI pingValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002417")]
	[SerializeField]
	public TextMeshProUGUI warningIcon;

	[Cpp2IlInjected.Token(Token = "0x6002B22")]
	[Cpp2IlInjected.Address(RVA = "0x64DC10", Offset = "0x64CC10", VA = "0x18064DC10")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B23")]
	[Cpp2IlInjected.Address(RVA = "0x64DE40", Offset = "0x64CE40", VA = "0x18064DE40")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B24")]
	[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
	private void SetShowLogic(int obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B25")]
	[Cpp2IlInjected.Address(RVA = "0x64DF60", Offset = "0x64CF60", VA = "0x18064DF60")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B26")]
	[Cpp2IlInjected.Address(RVA = "0x64E640", Offset = "0x64D640", VA = "0x18064E640")]
	private void CloseUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B27")]
	[Cpp2IlInjected.Address(RVA = "0x64E780", Offset = "0x64D780", VA = "0x18064E780")]
	private void OpenUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B28")]
	[Cpp2IlInjected.Address(RVA = "0x64E8C0", Offset = "0x64D8C0", VA = "0x18064E8C0")]
	public ConnectionStateUI()
	{
	}
}
