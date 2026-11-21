using System.Runtime.InteropServices;
using Cinemachine;
using Cpp2IlInjected;
using Femur;
using GB.View.UI;
using TMPro;
using UnityEngine;
using UnityEngine.Localization.Components;
using UnityEngine.SceneManagement;

[Cpp2IlInjected.Token(Token = "0x200000E")]
public class CameraTrackingHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400003A")]
	public GameObject spectatingUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400003B")]
	public UIController spectatingUIController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400003C")]
	private int trackedPlayerIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400003D")]
	public float SpectatingLabelDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400003E")]
	private bool showingSpectatingLabel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400003F")]
	private float timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000040")]
	private float animFadeDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000041")]
	private bool scanRight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3D")]
	[Cpp2IlInjected.Token(Token = "0x4000042")]
	private bool overrideVisible;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000043")]
	public Transform SpectatingTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000044")]
	private Actor _SpectatingTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000045")]
	private bool _SpectatingAll;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000046")]
	private CMTargetGroupHandler _TargetGroupHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000047")]
	private CMTargetGroupPool _TargetGroups;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000048")]
	private bool _BlockShowingLabel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000049")]
	private TextMeshProUGUI _SpectatingText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400004A")]
	private LocalizeStringEvent _SpectatingLocStringEvent;

	[Cpp2IlInjected.Token(Token = "0x600003D")]
	[Cpp2IlInjected.Address(RVA = "0x3C0E70", Offset = "0x3BFE70", VA = "0x1803C0E70")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600003E")]
	[Cpp2IlInjected.Address(RVA = "0x3C1410", Offset = "0x3C0410", VA = "0x1803C1410")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600003F")]
	[Cpp2IlInjected.Address(RVA = "0x3C1910", Offset = "0x3C0910", VA = "0x1803C1910")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000040")]
	[Cpp2IlInjected.Address(RVA = "0x3C1990", Offset = "0x3C0990", VA = "0x1803C1990")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000041")]
	[Cpp2IlInjected.Address(RVA = "0x3C1FC0", Offset = "0x3C0FC0", VA = "0x1803C1FC0")]
	private void SetSpectatingText(bool showSpectating)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000042")]
	[Cpp2IlInjected.Address(RVA = "0x3C26D0", Offset = "0x3C16D0", VA = "0x1803C26D0")]
	private void OnLocalBeastsDead(CinemachineTargetGroup.Target t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000043")]
	[Cpp2IlInjected.Address(RVA = "0x3C2A10", Offset = "0x3C1A10", VA = "0x1803C2A10")]
	private bool TryTrackLocalPlayers()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000044")]
	[Cpp2IlInjected.Address(RVA = "0x3C2B90", Offset = "0x3C1B90", VA = "0x1803C2B90")]
	private void OnClientDisconnect(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000045")]
	[Cpp2IlInjected.Address(RVA = "0x3C2BA0", Offset = "0x3C1BA0", VA = "0x1803C2BA0")]
	public void SetSpecatatingTextEnabled(bool enabled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000046")]
	[Cpp2IlInjected.Address(RVA = "0x3C2C10", Offset = "0x3C1C10", VA = "0x1803C2C10")]
	private void SetSpectatingLabel(string text, bool overrideDuration = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000047")]
	[Cpp2IlInjected.Address(RVA = "0x3C2E50", Offset = "0x3C1E50", VA = "0x1803C2E50")]
	private void ShowActorName([Optional] Actor actor, bool showAll = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000048")]
	[Cpp2IlInjected.Address(RVA = "0x3C3210", Offset = "0x3C2210", VA = "0x1803C3210")]
	private void HideActorName(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000049")]
	[Cpp2IlInjected.Address(RVA = "0x3C34C0", Offset = "0x3C24C0", VA = "0x1803C34C0")]
	private void OnSceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600004A")]
	[Cpp2IlInjected.Address(RVA = "0x3C34D0", Offset = "0x3C24D0", VA = "0x1803C34D0")]
	private void CheckValidInCurrentScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600004B")]
	[Cpp2IlInjected.Address(RVA = "0x3C35F0", Offset = "0x3C25F0", VA = "0x1803C35F0")]
	public CameraTrackingHandler()
	{
	}
}
