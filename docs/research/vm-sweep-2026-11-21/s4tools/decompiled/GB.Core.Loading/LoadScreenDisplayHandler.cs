using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Data.Loading;
using TMPro;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.Localization.Components;
using UnityEngine.ResourceManagement.AsyncOperations;
using UnityEngine.UI;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007BE")]
public class LoadScreenDisplayHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002764")]
	[SerializeField]
	private RawImage _backgroundImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002765")]
	[SerializeField]
	private RawImage _foregroundImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002766")]
	[SerializeField]
	private LocalizeStringEvent _mainTitle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002767")]
	[SerializeField]
	private LocalizeStringEvent _subTitle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002768")]
	[SerializeField]
	private TextMeshProUGUI _loadingText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002769")]
	[SerializeField]
	private Canvas _loadingCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400276A")]
	[SerializeField]
	private RectTransform _loadingTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400276B")]
	[SerializeField]
	private Transform _layoutParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400276C")]
	public Image ProgressBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400276D")]
	private Dictionary<Object, LoadScreenLayoutManager> _forgroundLayouts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400276E")]
	[SerializeField]
	private AssetReference _LoadingScreenArchieve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400276F")]
	private string _subTitleCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002770")]
	private string _titleCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002771")]
	private string _backgroundLevel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4002772")]
	private string _gameMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002773")]
	private LoadingScreenArchive _screenArchieve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002774")]
	private LoadScreenLayoutManager _currentLayout;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002775")]
	private float _totalLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002777")]
	private List<ICompleteTracker> _loadingTasks;

	[Cpp2IlInjected.Token(Token = "0x170004BB")]
	public bool IsLoading
	{
		[Cpp2IlInjected.Token(Token = "0x6002F52")]
		[Cpp2IlInjected.Address(RVA = "0x652BC0", Offset = "0x651BC0", VA = "0x180652BC0")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002F53")]
		[Cpp2IlInjected.Address(RVA = "0x6C2F80", Offset = "0x6C1F80", VA = "0x1806C2F80")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004BC")]
	public List<ICompleteTracker> LoadTasks
	{
		[Cpp2IlInjected.Token(Token = "0x6002F5B")]
		[Cpp2IlInjected.Address(RVA = "0x59C6A0", Offset = "0x59B6A0", VA = "0x18059C6A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002F54")]
	[Cpp2IlInjected.Address(RVA = "0x6C2F90", Offset = "0x6C1F90", VA = "0x1806C2F90")]
	public void LoadConfig()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F55")]
	[Cpp2IlInjected.Address(RVA = "0x6C3160", Offset = "0x6C2160", VA = "0x1806C3160")]
	private void OnArchieveLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F56")]
	[Cpp2IlInjected.Address(RVA = "0x6C3550", Offset = "0x6C2550", VA = "0x1806C3550")]
	public bool HasLoadedConfig()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002F57")]
	[Cpp2IlInjected.Address(RVA = "0x6C3640", Offset = "0x6C2640", VA = "0x1806C3640")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F58")]
	[Cpp2IlInjected.Address(RVA = "0x6C3950", Offset = "0x6C2950", VA = "0x1806C3950")]
	private void NetClientExit_OnClientDisconnected(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F59")]
	[Cpp2IlInjected.Address(RVA = "0x6C3960", Offset = "0x6C2960", VA = "0x1806C3960")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F5A")]
	[Cpp2IlInjected.Address(RVA = "0x6C3C90", Offset = "0x6C2C90", VA = "0x1806C3C90")]
	public void Reregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F5C")]
	[Cpp2IlInjected.Address(RVA = "0x6C3F20", Offset = "0x6C2F20", VA = "0x1806C3F20")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F5D")]
	[Cpp2IlInjected.Address(RVA = "0x6C4170", Offset = "0x6C3170", VA = "0x1806C4170")]
	private void SetTotalLoaded(float loadedClients)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F5E")]
	[Cpp2IlInjected.Address(RVA = "0x6C4180", Offset = "0x6C3180", VA = "0x1806C4180")]
	public void SetSceneLoading(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F5F")]
	[Cpp2IlInjected.Address(RVA = "0x6C42D0", Offset = "0x6C32D0", VA = "0x1806C42D0")]
	public void SetGameModeLoading(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F60")]
	[Cpp2IlInjected.Address(RVA = "0x6C4420", Offset = "0x6C3420", VA = "0x1806C4420")]
	public void SetSubTitle(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F61")]
	[Cpp2IlInjected.Address(RVA = "0x6C4780", Offset = "0x6C3780", VA = "0x1806C4780")]
	public void SetTitle(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F62")]
	[Cpp2IlInjected.Address(RVA = "0x6C4AE0", Offset = "0x6C3AE0", VA = "0x1806C4AE0")]
	public void GenerateLoadingScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F63")]
	[Cpp2IlInjected.Address(RVA = "0x6C4B20", Offset = "0x6C3B20", VA = "0x1806C4B20")]
	public void SelectTitle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F64")]
	[Cpp2IlInjected.Address(RVA = "0x6C4BA0", Offset = "0x6C3BA0", VA = "0x1806C4BA0")]
	public void SelectSubTitle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F65")]
	[Cpp2IlInjected.Address(RVA = "0x6C4C20", Offset = "0x6C3C20", VA = "0x1806C4C20")]
	public void SelectBackgroundImage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F66")]
	[Cpp2IlInjected.Address(RVA = "0x6C5230", Offset = "0x6C4230", VA = "0x1806C5230")]
	public void SelectOverlay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F67")]
	[Cpp2IlInjected.Address(RVA = "0x6C5A10", Offset = "0x6C4A10", VA = "0x1806C5A10")]
	private LoadScreenLayoutManager GetLayoutFor(LoadingScreenArchive.Hint selectedHint)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002F68")]
	[Cpp2IlInjected.Address(RVA = "0x6C5FD0", Offset = "0x6C4FD0", VA = "0x1806C5FD0")]
	public void ShowImage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F69")]
	[Cpp2IlInjected.Address(RVA = "0x6C61B0", Offset = "0x6C51B0", VA = "0x1806C61B0")]
	public void HideImage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F6A")]
	[Cpp2IlInjected.Address(RVA = "0x6C6340", Offset = "0x6C5340", VA = "0x1806C6340")]
	public void RepositionImage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F6B")]
	[Cpp2IlInjected.Address(RVA = "0x6C67F0", Offset = "0x6C57F0", VA = "0x1806C67F0")]
	public Texture RandomImage(Texture[] options)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002F6C")]
	[Cpp2IlInjected.Address(RVA = "0x6C6880", Offset = "0x6C5880", VA = "0x1806C6880")]
	public void SetupForMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F6D")]
	[Cpp2IlInjected.Address(RVA = "0x6C6910", Offset = "0x6C5910", VA = "0x1806C6910")]
	public LoadScreenDisplayHandler()
	{
	}
}
