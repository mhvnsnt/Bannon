using System.Runtime.InteropServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Localization;
using UnityEngine.SceneManagement;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x200055E")]
public class SystemWarning : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BE2")]
	[SerializeField]
	private string _codeMainUserLost;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BE3")]
	private string _mainUserLostMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BE4")]
	private BasePlatformManager _manager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001BE5")]
	private int mainLocalID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001BE6")]
	private bool _forced;

	[Cpp2IlInjected.Token(Token = "0x170002AD")]
	private BasePlatformManager Manager
	{
		[Cpp2IlInjected.Token(Token = "0x6001F02")]
		[Cpp2IlInjected.Address(RVA = "0x56EA00", Offset = "0x56DA00", VA = "0x18056EA00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001F03")]
	[Cpp2IlInjected.Address(RVA = "0x56EB60", Offset = "0x56DB60", VA = "0x18056EB60")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F04")]
	[Cpp2IlInjected.Address(RVA = "0x56EE40", Offset = "0x56DE40", VA = "0x18056EE40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F05")]
	[Cpp2IlInjected.Address(RVA = "0x56F0E0", Offset = "0x56E0E0", VA = "0x18056F0E0")]
	private void SceneManager_activeSceneChanged(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F06")]
	[Cpp2IlInjected.Address(RVA = "0x56F1C0", Offset = "0x56E1C0", VA = "0x18056F1C0")]
	private void OnPlatformSleepChanged(bool IsSleeping)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F07")]
	[Cpp2IlInjected.Address(RVA = "0x56F260", Offset = "0x56E260", VA = "0x18056F260")]
	public void LoadLanguage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F08")]
	[Cpp2IlInjected.Address(RVA = "0x56F270", Offset = "0x56E270", VA = "0x18056F270")]
	private void StringLoader_OnLanguageLoaded([Optional] Locale locale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F09")]
	[Cpp2IlInjected.Address(RVA = "0x56F460", Offset = "0x56E460", VA = "0x18056F460")]
	private void PlatformEvents_OnMainUserStateEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F0A")]
	[Cpp2IlInjected.Address(RVA = "0x56F720", Offset = "0x56E720", VA = "0x18056F720")]
	private void SignoutOkButton()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F0B")]
	[Cpp2IlInjected.Address(RVA = "0x56F990", Offset = "0x56E990", VA = "0x18056F990")]
	private void OnPrimUserLost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F0C")]
	[Cpp2IlInjected.Address(RVA = "0x56FAF0", Offset = "0x56EAF0", VA = "0x18056FAF0")]
	private void ForceMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F0D")]
	[Cpp2IlInjected.Address(RVA = "0x5703F0", Offset = "0x56F3F0", VA = "0x1805703F0")]
	public SystemWarning()
	{
	}
}
