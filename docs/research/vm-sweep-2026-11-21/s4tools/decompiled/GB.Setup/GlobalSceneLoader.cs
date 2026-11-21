using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Config;
using GB.Core.Bootstrappers;
using GB.Core.Loading;
using GB.Data.Loading;
using GB.UI.Utils;
using GB.View.UI;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;
using UnityEngine.UI;

namespace GB.Setup;

[Cpp2IlInjected.Token(Token = "0x200050E")]
public class GlobalSceneLoader : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200050F")]
	private struct LogoSplash
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001A26")]
		public float fadeInTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001A27")]
		public Texture2D logoImage;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A28")]
		public float showTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4001A29")]
		public float fadeOutTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A2A")]
		public float fadeScale;

		[Cpp2IlInjected.Token(Token = "0x6001CE5")]
		[Cpp2IlInjected.Address(RVA = "0x523190", Offset = "0x522190", VA = "0x180523190")]
		public LogoSplash(Texture2D _logo, float _fadeIn, float _fadeOut, float _show, float _fadeScale)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000510")]
	public delegate bool ScreenWaitingCheckDelegate();

	[Cpp2IlInjected.Token(Token = "0x2000511")]
	[CompilerGenerated]
	private sealed class _003CLoadGlobal_003Ed__44 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A2B")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A2C")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A2D")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A2E")]
		private AsyncOperationHandle<GameObject> _003CglobalCreator_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4001A2F")]
		private int _003Ci_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x4001A30")]
		private IDeferredActivator _003Cactivator_003E5__4;

		[Cpp2IlInjected.Token(Token = "0x17000275")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CED")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000276")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CEF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CEA")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadGlobal_003Ed__44(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CEB")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CEC")]
		[Cpp2IlInjected.Address(RVA = "0x5232D0", Offset = "0x5222D0", VA = "0x1805232D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CEE")]
		[Cpp2IlInjected.Address(RVA = "0x524500", Offset = "0x523500", VA = "0x180524500", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000512")]
	[CompilerGenerated]
	private sealed class _003CLoadAsyncResources_003Ed__45 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A31")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A32")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A33")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A34")]
		private int _003Ci_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001A35")]
		private IPostAsyncLoadingActivator _003Cactivator_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000277")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CF3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000278")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CF5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF0")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadAsyncResources_003Ed__45(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF2")]
		[Cpp2IlInjected.Address(RVA = "0x524550", Offset = "0x523550", VA = "0x180524550", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF4")]
		[Cpp2IlInjected.Address(RVA = "0x525200", Offset = "0x524200", VA = "0x180525200", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000513")]
	[CompilerGenerated]
	private sealed class _003CLoadMenu_003Ed__46 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A36")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A37")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A38")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000279")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CF9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700027A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CFB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadMenu_003Ed__46(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CF8")]
		[Cpp2IlInjected.Address(RVA = "0x525250", Offset = "0x524250", VA = "0x180525250", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CFA")]
		[Cpp2IlInjected.Address(RVA = "0x5253F0", Offset = "0x5243F0", VA = "0x1805253F0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000514")]
	[CompilerGenerated]
	private sealed class _003CFadeLoading_003Ed__47 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A39")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A3A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A3B")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A3C")]
		private float _003Ctime_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700027B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CFF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700027C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001D01")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CFC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CFadeLoading_003Ed__47(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CFD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CFE")]
		[Cpp2IlInjected.Address(RVA = "0x525440", Offset = "0x524440", VA = "0x180525440", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001D00")]
		[Cpp2IlInjected.Address(RVA = "0x525580", Offset = "0x524580", VA = "0x180525580", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000515")]
	[CompilerGenerated]
	private sealed class _003CDisplaySplashScreen_003Ed__49 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A3D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A3E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A3F")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A40")]
		public int splash;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001A41")]
		public ScreenWaitingCheckDelegate isWaitingCheck;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001A42")]
		private float _003Ctime_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
		[Cpp2IlInjected.Token(Token = "0x4001A43")]
		private float _003CchangeSize_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x1700027D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001D05")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700027E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001D07")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001D02")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDisplaySplashScreen_003Ed__49(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001D03")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001D04")]
		[Cpp2IlInjected.Address(RVA = "0x5255D0", Offset = "0x5245D0", VA = "0x1805255D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001D06")]
		[Cpp2IlInjected.Address(RVA = "0x526030", Offset = "0x525030", VA = "0x180526030", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000517")]
	[CompilerGenerated]
	private sealed class _003CStart_003Ed__52 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A46")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A47")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A48")]
		public GlobalSceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A49")]
		private int _003Ci_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700027F")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001D0E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000280")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001D10")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001D0B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStart_003Ed__52(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001D0C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001D0D")]
		[Cpp2IlInjected.Address(RVA = "0x5260D0", Offset = "0x5250D0", VA = "0x1805260D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001D0F")]
		[Cpp2IlInjected.Address(RVA = "0x527030", Offset = "0x526030", VA = "0x180527030", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001A0C")]
	public static GlobalSceneLoader Instance;

	[Cpp2IlInjected.Token(Token = "0x4001A0D")]
	public static readonly string BOOT_LOAD_SCENE;

	[Cpp2IlInjected.Token(Token = "0x4001A0E")]
	public static readonly bool LocalAssets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A0F")]
	[SerializeField]
	private AssetReference _globalAssetRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A10")]
	[SerializeField]
	private GBConfigData _config;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A11")]
	[SerializeField]
	private List<ResourceCache> _resourceList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A12")]
	[SerializeField]
	private ResourceCache _debugResources;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A13")]
	[SerializeField]
	private List<ResourceObject> _resourceItemsList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A14")]
	[SerializeField]
	private List<LogoSplash> _logos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001A15")]
	[SerializeField]
	private RawImage _logoImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001A16")]
	[SerializeField]
	private float _loadFadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001A17")]
	[SerializeField]
	private GameObject _loadingScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001A18")]
	[SerializeField]
	private CanvasGroup _loadCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001A19")]
	[SerializeField]
	private UIController _loadingUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001A1A")]
	[SerializeField]
	private GameObject _bootCameraHelper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001A1B")]
	[SerializeField]
	private LoadingBar _loadBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001A1C")]
	private AsyncOperation globalLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001A1D")]
	private SceneLoadTask menuLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001A1E")]
	private bool _skipping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x91")]
	[Cpp2IlInjected.Token(Token = "0x4001A1F")]
	private bool _startResourcesLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001A20")]
	private NetworkBootstrapper _networkSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001A21")]
	private List<IDeferredActivator> m_DefferedActivators;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001A22")]
	private List<IAsyncResourceLoader> m_AsyncResourceLoaders;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001A23")]
	private List<IPostAsyncLoadingActivator> m_PostAsyncLoadingActivators;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001A24")]
	private AssetsDownloader _downloader;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001A25")]
	private bool _needsToReload;

	[Cpp2IlInjected.Token(Token = "0x17000273")]
	public static bool FastLoadMode
	{
		[Cpp2IlInjected.Token(Token = "0x6001CC7")]
		[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000274")]
	public bool StartResourcesLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x6001CC8")]
		[Cpp2IlInjected.Address(RVA = "0x5214D0", Offset = "0x5204D0", VA = "0x1805214D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001CC6")]
	[Cpp2IlInjected.Address(RVA = "0x521470", Offset = "0x520470", VA = "0x180521470")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CC9")]
	[Cpp2IlInjected.Address(RVA = "0x5214E0", Offset = "0x5204E0", VA = "0x1805214E0")]
	private void RegisterDeferredActivatorInternal(IDeferredActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCA")]
	[Cpp2IlInjected.Address(RVA = "0x521580", Offset = "0x520580", VA = "0x180521580")]
	private void RegisterAsyncResourceLoaderInternal(IAsyncResourceLoader loader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCB")]
	[Cpp2IlInjected.Address(RVA = "0x521620", Offset = "0x520620", VA = "0x180521620")]
	private void RegisterPostAsyncLoadingActivatorInternal(IPostAsyncLoadingActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCC")]
	[Cpp2IlInjected.Address(RVA = "0x5216C0", Offset = "0x5206C0", VA = "0x1805216C0")]
	private void UnregisterDeferredActivatorInternal(IDeferredActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCD")]
	[Cpp2IlInjected.Address(RVA = "0x521720", Offset = "0x520720", VA = "0x180521720")]
	private void UnregisterAsyncResourceLoaderInternal(IAsyncResourceLoader loader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCE")]
	[Cpp2IlInjected.Address(RVA = "0x521780", Offset = "0x520780", VA = "0x180521780")]
	private void UnregisterPostAsyncLoadingActivatorInternal(IPostAsyncLoadingActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CCF")]
	[Cpp2IlInjected.Address(RVA = "0x5217E0", Offset = "0x5207E0", VA = "0x1805217E0")]
	public static void RegisterDeferredActivator(IDeferredActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD0")]
	[Cpp2IlInjected.Address(RVA = "0x5219E0", Offset = "0x5209E0", VA = "0x1805219E0")]
	public static void RegisterAsyncResourceLoader(IAsyncResourceLoader loader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD1")]
	[Cpp2IlInjected.Address(RVA = "0x521BE0", Offset = "0x520BE0", VA = "0x180521BE0")]
	public static void RegisterPostAsyncLoadingActivator(IPostAsyncLoadingActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD2")]
	[Cpp2IlInjected.Address(RVA = "0x521DE0", Offset = "0x520DE0", VA = "0x180521DE0")]
	public static void UnregisterDeferredActivator(IDeferredActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD3")]
	[Cpp2IlInjected.Address(RVA = "0x521F70", Offset = "0x520F70", VA = "0x180521F70")]
	public static void UnregisterAsyncResourceLoader(IAsyncResourceLoader loader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD4")]
	[Cpp2IlInjected.Address(RVA = "0x522100", Offset = "0x521100", VA = "0x180522100")]
	public static void UnregisterPostAsyncLoadingActivator(IPostAsyncLoadingActivator activator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD5")]
	[Cpp2IlInjected.Address(RVA = "0x522290", Offset = "0x521290", VA = "0x180522290")]
	[IteratorStateMachine(typeof(_003CLoadGlobal_003Ed__44))]
	private IEnumerator LoadGlobal()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD6")]
	[Cpp2IlInjected.Address(RVA = "0x5222E0", Offset = "0x5212E0", VA = "0x1805222E0")]
	[IteratorStateMachine(typeof(_003CLoadAsyncResources_003Ed__45))]
	private IEnumerator LoadAsyncResources()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD7")]
	[Cpp2IlInjected.Address(RVA = "0x522330", Offset = "0x521330", VA = "0x180522330")]
	[IteratorStateMachine(typeof(_003CLoadMenu_003Ed__46))]
	private IEnumerator LoadMenu()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD8")]
	[Cpp2IlInjected.Address(RVA = "0x522380", Offset = "0x521380", VA = "0x180522380")]
	[IteratorStateMachine(typeof(_003CFadeLoading_003Ed__47))]
	private IEnumerator FadeLoading()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CD9")]
	[Cpp2IlInjected.Address(RVA = "0x5223D0", Offset = "0x5213D0", VA = "0x1805223D0")]
	[IteratorStateMachine(typeof(_003CDisplaySplashScreen_003Ed__49))]
	private IEnumerator DisplaySplashScreen(int splash, ScreenWaitingCheckDelegate isWaitingCheck)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDA")]
	[Cpp2IlInjected.Address(RVA = "0x522440", Offset = "0x521440", VA = "0x180522440")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDB")]
	[Cpp2IlInjected.Address(RVA = "0x5225E0", Offset = "0x5215E0", VA = "0x1805225E0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDC")]
	[Cpp2IlInjected.Address(RVA = "0x5227C0", Offset = "0x5217C0", VA = "0x1805227C0")]
	[IteratorStateMachine(typeof(_003CStart_003Ed__52))]
	private IEnumerator Start()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDD")]
	[Cpp2IlInjected.Address(RVA = "0x522810", Offset = "0x521810", VA = "0x180522810")]
	private bool IsBlocked()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDE")]
	[Cpp2IlInjected.Address(RVA = "0x522A70", Offset = "0x521A70", VA = "0x180522A70")]
	private bool IsWaitingOnAsyncResourceLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001CDF")]
	[Cpp2IlInjected.Address(RVA = "0x522B50", Offset = "0x521B50", VA = "0x180522B50")]
	private bool AnyButtonCheck()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001CE0")]
	[Cpp2IlInjected.Address(RVA = "0x522E60", Offset = "0x521E60", VA = "0x180522E60")]
	public GlobalSceneLoader()
	{
	}
}
