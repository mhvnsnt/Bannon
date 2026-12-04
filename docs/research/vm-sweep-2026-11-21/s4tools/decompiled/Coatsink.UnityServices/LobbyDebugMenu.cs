using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.UI;

namespace Coatsink.UnityServices;

[Cpp2IlInjected.Token(Token = "0x2000431")]
public class LobbyDebugMenu : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001694")]
	[SerializeField]
	private GameObject _menuPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001695")]
	[SerializeField]
	private TMP_InputField _roomCodeField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001696")]
	[SerializeField]
	private Button _joinLobbyButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001697")]
	[SerializeField]
	private Toggle _crossplayToggle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001698")]
	[SerializeField]
	private InputActionReference _colourUpAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001699")]
	[SerializeField]
	private InputActionReference _colourDownAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400169A")]
	[SerializeField]
	private InputActionReference _showPlayerNameAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400169B")]
	private bool _isVisible;

	[Cpp2IlInjected.Token(Token = "0x6001765")]
	[Cpp2IlInjected.Address(RVA = "0x4B5450", Offset = "0x4B4450", VA = "0x1804B5450")]
	public void ToggleMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001766")]
	[Cpp2IlInjected.Address(RVA = "0x4B5630", Offset = "0x4B4630", VA = "0x1804B5630")]
	public void SetJoinCode(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001767")]
	[Cpp2IlInjected.Address(RVA = "0x4B5790", Offset = "0x4B4790", VA = "0x1804B5790")]
	public void SetIsJoinButtonInteractable(bool visible)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001768")]
	[Cpp2IlInjected.Address(RVA = "0x4B58F0", Offset = "0x4B48F0", VA = "0x1804B58F0")]
	public void SetIsCrossplayToggleInteractable(bool visible)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001769")]
	[Cpp2IlInjected.Address(RVA = "0x4B5A50", Offset = "0x4B4A50", VA = "0x1804B5A50")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176A")]
	[Cpp2IlInjected.Address(RVA = "0x4B5C10", Offset = "0x4B4C10", VA = "0x1804B5C10")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176B")]
	[Cpp2IlInjected.Address(RVA = "0x4B5DD0", Offset = "0x4B4DD0", VA = "0x1804B5DD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176C")]
	[Cpp2IlInjected.Address(RVA = "0x4B6080", Offset = "0x4B5080", VA = "0x1804B6080")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176D")]
	[Cpp2IlInjected.Address(RVA = "0x4B6140", Offset = "0x4B5140", VA = "0x1804B6140")]
	private void OnShowPlayerNameAction(InputAction.CallbackContext context)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176E")]
	[Cpp2IlInjected.Address(RVA = "0x4B6300", Offset = "0x4B5300", VA = "0x1804B6300")]
	private void OnLobbyJoined()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600176F")]
	[Cpp2IlInjected.Address(RVA = "0x4B6530", Offset = "0x4B5530", VA = "0x1804B6530")]
	private void OnLobbyLeft()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001770")]
	[Cpp2IlInjected.Address(RVA = "0x4B6560", Offset = "0x4B5560", VA = "0x1804B6560")]
	public void OnJoinButtonPressed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001771")]
	[Cpp2IlInjected.Address(RVA = "0x4B67C0", Offset = "0x4B57C0", VA = "0x1804B67C0")]
	private void JoinLobbyViaCodeInternal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001772")]
	[Cpp2IlInjected.Address(RVA = "0x4B6A20", Offset = "0x4B5A20", VA = "0x1804B6A20")]
	public void OnCrossplayToggled(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001773")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyDebugMenu()
	{
	}
}
