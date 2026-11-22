using System;
using System.Reflection;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Data.Loading;
using GB.Setup;
using UnityEditor.PostProcessing;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200016F")]
public class GraphicsManager : MonoBehaviour, IDeferredActivator
{
	[Cpp2IlInjected.Token(Token = "0x2000170")]
	public class SavedSettings
	{
		[Cpp2IlInjected.Token(Token = "0x170000BA")]
		public bool Fullscreen
		{
			[Cpp2IlInjected.Token(Token = "0x60007B9")]
			[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40")]
			[CompilerGenerated]
			get
			{
				return default(bool);
			}
			[Cpp2IlInjected.Token(Token = "0x60007BA")]
			[Cpp2IlInjected.Address(RVA = "0x493B50", Offset = "0x492B50", VA = "0x180493B50")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000BB")]
		public int ScreenWidth
		{
			[Cpp2IlInjected.Token(Token = "0x60007BB")]
			[Cpp2IlInjected.Address(RVA = "0x59AE70", Offset = "0x599E70", VA = "0x18059AE70")]
			[CompilerGenerated]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x60007BC")]
			[Cpp2IlInjected.Address(RVA = "0x5AE850", Offset = "0x5AD850", VA = "0x1805AE850")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000BC")]
		public int ScreenHeight
		{
			[Cpp2IlInjected.Token(Token = "0x60007BD")]
			[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
			[CompilerGenerated]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x60007BE")]
			[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170000BD")]
		public GraphicsSettings Graphics
		{
			[Cpp2IlInjected.Token(Token = "0x60007BF")]
			[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
			[CompilerGenerated]
			get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x60007C0")]
			[Cpp2IlInjected.Address(RVA = "0x3D5DD0", Offset = "0x3D4DD0", VA = "0x1803D5DD0")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60007C1")]
		[Cpp2IlInjected.Address(RVA = "0x725980", Offset = "0x724980", VA = "0x180725980")]
		public static bool operator ==(SavedSettings a, SavedSettings b)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60007C2")]
		[Cpp2IlInjected.Address(RVA = "0x725AE0", Offset = "0x724AE0", VA = "0x180725AE0")]
		public static bool operator !=(SavedSettings a, SavedSettings b)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60007C3")]
		[Cpp2IlInjected.Address(RVA = "0x725C40", Offset = "0x724C40", VA = "0x180725C40", Slot = "0")]
		public override bool Equals(object other)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60007C4")]
		[Cpp2IlInjected.Address(RVA = "0x725DD0", Offset = "0x724DD0", VA = "0x180725DD0")]
		public static SavedSettings Clone(SavedSettings source)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60007C5")]
		[Cpp2IlInjected.Address(RVA = "0x725E90", Offset = "0x724E90", VA = "0x180725E90", Slot = "2")]
		public override int GetHashCode()
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x60007C6")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public SavedSettings()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40005CF")]
	private static GraphicsManager _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40005D0")]
	private GraphicsTracker _tracker;

	[Cpp2IlInjected.Token(Token = "0x40005D1")]
	private const string _fpsCapKey = "-fpscap";

	[Cpp2IlInjected.Token(Token = "0x40005D2")]
	private static FieldInfo MainLightCastShadows_FieldInfo;

	[Cpp2IlInjected.Token(Token = "0x40005D3")]
	private static FieldInfo MainLightShadowmapResolution_FieldInfo;

	[Cpp2IlInjected.Token(Token = "0x40005D4")]
	private static FieldInfo AdditionalLightCastsShadows_FieldInfo;

	[Cpp2IlInjected.Token(Token = "0x40005D5")]
	private static FieldInfo AdditionalLightShadowmapResolution_FieldInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40005D6")]
	[SerializeField]
	private ResourceCache _resources;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40005D8")]
	public SavedSettings settings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40005D9")]
	private bool m_AppliedSettings;

	[Cpp2IlInjected.Token(Token = "0x170000B8")]
	public static GraphicsManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60007A6")]
		[Cpp2IlInjected.Address(RVA = "0x723500", Offset = "0x722500", VA = "0x180723500")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000B9")]
	public IDataCache Resources
	{
		[Cpp2IlInjected.Token(Token = "0x60007A7")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000012")]
	public event Action<GraphicsSettings> GFXSettingsUpdate
	{
		[Cpp2IlInjected.Token(Token = "0x60007A8")]
		[Cpp2IlInjected.Address(RVA = "0x723540", Offset = "0x722540", VA = "0x180723540")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60007A9")]
		[Cpp2IlInjected.Address(RVA = "0x723650", Offset = "0x722650", VA = "0x180723650")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60007A5")]
	[Cpp2IlInjected.Address(RVA = "0x7234C0", Offset = "0x7224C0", VA = "0x1807234C0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007AA")]
	[Cpp2IlInjected.Address(RVA = "0x723760", Offset = "0x722760", VA = "0x180723760")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007AB")]
	[Cpp2IlInjected.Address(RVA = "0x723A70", Offset = "0x722A70", VA = "0x180723A70", Slot = "4")]
	public void BeginDeferredActivation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007AC")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "5")]
	public bool HasFinishedDeferredActivation()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60007AD")]
	[Cpp2IlInjected.Address(RVA = "0x723A80", Offset = "0x722A80", VA = "0x180723A80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007AE")]
	[Cpp2IlInjected.Address(RVA = "0x723CD0", Offset = "0x722CD0", VA = "0x180723CD0")]
	private SavedSettings DefaultSettings()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007AF")]
	[Cpp2IlInjected.Address(RVA = "0x723F80", Offset = "0x722F80", VA = "0x180723F80")]
	private void SetupURPFields()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B0")]
	[Cpp2IlInjected.Address(RVA = "0x724100", Offset = "0x723100", VA = "0x180724100")]
	public void LoadSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B1")]
	[Cpp2IlInjected.Address(RVA = "0x724960", Offset = "0x723960", VA = "0x180724960")]
	public void PrepSaveSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B2")]
	[Cpp2IlInjected.Address(RVA = "0x724A60", Offset = "0x723A60", VA = "0x180724A60")]
	public void SaveSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B3")]
	[Cpp2IlInjected.Address(RVA = "0x724B10", Offset = "0x723B10", VA = "0x180724B10")]
	public void SaveSettings(SavedSettings newSettings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B4")]
	[Cpp2IlInjected.Address(RVA = "0x724B20", Offset = "0x723B20", VA = "0x180724B20")]
	public void ResetSettings(bool save = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B5")]
	[Cpp2IlInjected.Address(RVA = "0x724B70", Offset = "0x723B70", VA = "0x180724B70")]
	public void ReapplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B6")]
	[Cpp2IlInjected.Address(RVA = "0x724B90", Offset = "0x723B90", VA = "0x180724B90")]
	public void ApplySettings(SavedSettings newSettings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007B7")]
	[Cpp2IlInjected.Address(RVA = "0x7258E0", Offset = "0x7248E0", VA = "0x1807258E0")]
	public GraphicsSettings GetSettingsDataForQuality(int qualityValue)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007B8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GraphicsManager()
	{
	}
}
