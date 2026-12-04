using System.Collections.Generic;
using System.Runtime.InteropServices;
using CS.CorePlatform;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using GB.View.UI;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A6")]
public class ScoreboardHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026F0")]
	[SerializeField]
	private RectTransform _layoutParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026F1")]
	private List<BoardEntry> _activeEntries;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026F2")]
	private AnimFloat _AnimFloat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026F3")]
	private CanvasGroup scoreboardCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026F4")]
	private UIController uiController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026F5")]
	[SerializeField]
	private GameObject _BaseEntry;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40026F6")]
	private bool scoreboardVisible;

	[Cpp2IlInjected.Token(Token = "0x6002EBF")]
	[Cpp2IlInjected.Address(RVA = "0x6961E0", Offset = "0x6951E0", VA = "0x1806961E0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC0")]
	[Cpp2IlInjected.Address(RVA = "0x696630", Offset = "0x695630", VA = "0x180696630")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC1")]
	[Cpp2IlInjected.Address(RVA = "0x696A40", Offset = "0x695A40", VA = "0x180696A40")]
	private void UpdatedPlaylistLength(NetInt playlistLength)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC2")]
	[Cpp2IlInjected.Address(RVA = "0x696C00", Offset = "0x695C00", VA = "0x180696C00")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC3")]
	[Cpp2IlInjected.Address(RVA = "0x696DF0", Offset = "0x695DF0", VA = "0x180696DF0")]
	public void SetScoreboardVisible(bool makeVisible, float duration = 0.15f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC4")]
	[Cpp2IlInjected.Address(RVA = "0x696F50", Offset = "0x695F50", VA = "0x180696F50")]
	private void OnClientStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC5")]
	[Cpp2IlInjected.Address(RVA = "0x697200", Offset = "0x696200", VA = "0x180697200")]
	private void OnPlayerAdded(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC6")]
	[Cpp2IlInjected.Address(RVA = "0x697450", Offset = "0x696450", VA = "0x180697450")]
	private void OnPlayerUpdated(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC7")]
	[Cpp2IlInjected.Address(RVA = "0x697470", Offset = "0x696470", VA = "0x180697470")]
	private void OnPlayerRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC8")]
	[Cpp2IlInjected.Address(RVA = "0x6975A0", Offset = "0x6965A0", VA = "0x1806975A0")]
	private void OnPlatformAddedOrUpdated(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EC9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnPlatformRemoved(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ECA")]
	[Cpp2IlInjected.Address(RVA = "0x697770", Offset = "0x696770", VA = "0x180697770")]
	private void UpdateUI(NetBeast beast, [Optional] NetPlatform platform, bool forceImageReload = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ECB")]
	[Cpp2IlInjected.Address(RVA = "0x697890", Offset = "0x696890", VA = "0x180697890")]
	private void OnUserImageLoaded(BaseUserInfo userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ECC")]
	[Cpp2IlInjected.Address(RVA = "0x697C10", Offset = "0x696C10", VA = "0x180697C10")]
	public ScoreboardHandler()
	{
	}
}
