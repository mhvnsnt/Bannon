using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000782")]
public class ControlOverlayController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002663")]
	[SerializeField]
	private RawImage ControlOverlayRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002664")]
	[SerializeField]
	private Button ControlOverlayDismiss;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002665")]
	private GameObject _previousSelected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002666")]
	private string _previousSceneName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002667")]
	private bool _overlayActive;

	[Cpp2IlInjected.Token(Token = "0x6002DEA")]
	[Cpp2IlInjected.Address(RVA = "0x686CD0", Offset = "0x685CD0", VA = "0x180686CD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DEB")]
	[Cpp2IlInjected.Address(RVA = "0x686E70", Offset = "0x685E70", VA = "0x180686E70")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DEC")]
	[Cpp2IlInjected.Address(RVA = "0x686F10", Offset = "0x685F10", VA = "0x180686F10")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DED")]
	[Cpp2IlInjected.Address(RVA = "0x687050", Offset = "0x686050", VA = "0x180687050")]
	private void OnSceneChange(Scene scene, LoadSceneMode mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DEE")]
	[Cpp2IlInjected.Address(RVA = "0x687310", Offset = "0x686310", VA = "0x180687310")]
	private void HandleSceneChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DEF")]
	[Cpp2IlInjected.Address(RVA = "0x6873D0", Offset = "0x6863D0", VA = "0x1806873D0")]
	private void MatchCameraPos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF0")]
	[Cpp2IlInjected.Address(RVA = "0x6874C0", Offset = "0x6864C0", VA = "0x1806874C0")]
	private void ShowControlOverlay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF1")]
	[Cpp2IlInjected.Address(RVA = "0x687650", Offset = "0x686650", VA = "0x180687650")]
	private void HideControlOverlay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF2")]
	[Cpp2IlInjected.Address(RVA = "0x687760", Offset = "0x686760", VA = "0x180687760")]
	public ControlOverlayController()
	{
	}
}
