using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x2000758")]
public class CameraAnchors : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025A9")]
	private CameraAnchor _current;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025AA")]
	private CameraAnchor _dormentLoadChangeAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025AB")]
	private CameraAnchor _loadingAnchor;

	[Cpp2IlInjected.Token(Token = "0x40025AC")]
	public static Action OnAnchorChanged;

	[Cpp2IlInjected.Token(Token = "0x40025AD")]
	public static Action OnAnchorForceSet;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40025AE")]
	private CameraAnchor _targetAnchor;

	[Cpp2IlInjected.Token(Token = "0x17000486")]
	[HideInInspector]
	public CameraAnchor Current
	{
		[Cpp2IlInjected.Token(Token = "0x6002CCD")]
		[Cpp2IlInjected.Address(RVA = "0x6700C0", Offset = "0x66F0C0", VA = "0x1806700C0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002CCE")]
		[Cpp2IlInjected.Address(RVA = "0x670390", Offset = "0x66F390", VA = "0x180670390")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002CCC")]
	[Cpp2IlInjected.Address(RVA = "0x670070", Offset = "0x66F070", VA = "0x180670070")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CCF")]
	[Cpp2IlInjected.Address(RVA = "0x670410", Offset = "0x66F410", VA = "0x180670410")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD0")]
	[Cpp2IlInjected.Address(RVA = "0x670880", Offset = "0x66F880", VA = "0x180670880")]
	private void SceneChange(Scene prev, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD1")]
	[Cpp2IlInjected.Address(RVA = "0x6709D0", Offset = "0x66F9D0", VA = "0x1806709D0")]
	private void OnNetRoundOrganiserStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD2")]
	[Cpp2IlInjected.Address(RVA = "0x670C20", Offset = "0x66FC20", VA = "0x180670C20")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD3")]
	[Cpp2IlInjected.Address(RVA = "0x670F60", Offset = "0x66FF60", VA = "0x180670F60")]
	private void ForceLoadScreenRePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD4")]
	[Cpp2IlInjected.Address(RVA = "0x670FC0", Offset = "0x66FFC0", VA = "0x180670FC0")]
	public bool CanGoNext()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD5")]
	[Cpp2IlInjected.Address(RVA = "0x6710E0", Offset = "0x6700E0", VA = "0x1806710E0")]
	public void Next()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD6")]
	[Cpp2IlInjected.Address(RVA = "0x671130", Offset = "0x670130", VA = "0x180671130")]
	public bool CanGoPrev()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD7")]
	[Cpp2IlInjected.Address(RVA = "0x671250", Offset = "0x670250", VA = "0x180671250")]
	public void Prev()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD8")]
	[Cpp2IlInjected.Address(RVA = "0x6712A0", Offset = "0x6702A0", VA = "0x1806712A0")]
	private CameraAnchor CreateDefaultAnchor()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002CD9")]
	[Cpp2IlInjected.Address(RVA = "0x671630", Offset = "0x670630", VA = "0x180671630")]
	public bool ChangeToAnchor(CameraAnchor targetAnchor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDA")]
	[Cpp2IlInjected.Address(RVA = "0x671CC0", Offset = "0x670CC0", VA = "0x180671CC0")]
	private void SelectAnchor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDB")]
	[Cpp2IlInjected.Address(RVA = "0x672150", Offset = "0x671150", VA = "0x180672150")]
	private void HardSelectAnchor(CameraAnchor anchor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDC")]
	[Cpp2IlInjected.Address(RVA = "0x672470", Offset = "0x671470", VA = "0x180672470")]
	public void RegenAnchors()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDD")]
	[Cpp2IlInjected.Address(RVA = "0x6726D0", Offset = "0x6716D0", VA = "0x1806726D0")]
	private void OnLoadingScreenHidden()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDE")]
	[Cpp2IlInjected.Address(RVA = "0x672950", Offset = "0x671950", VA = "0x180672950")]
	private void OnLoadingScreenShown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CDF")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CameraAnchors()
	{
	}
}
