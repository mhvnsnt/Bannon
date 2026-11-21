using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004ED")]
public class CSNetworkStatus
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400198D")]
	private bool _hasConnection;

	[Cpp2IlInjected.Token(Token = "0x1700024B")]
	public bool HasConnection
	{
		[Cpp2IlInjected.Token(Token = "0x6001BCF")]
		[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001BD0")]
	[Cpp2IlInjected.Address(RVA = "0x50A630", Offset = "0x509630", VA = "0x18050A630")]
	public CSNetworkStatus()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BD1")]
	[Cpp2IlInjected.Address(RVA = "0x50A860", Offset = "0x509860", VA = "0x18050A860", Slot = "1")]
	~CSNetworkStatus()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BD2")]
	[Cpp2IlInjected.Address(RVA = "0x50AA60", Offset = "0x509A60", VA = "0x18050AA60")]
	public void CheckSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BD3")]
	[Cpp2IlInjected.Address(RVA = "0x50AAF0", Offset = "0x509AF0", VA = "0x18050AAF0")]
	private void OnConnectionChange(bool obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BD4")]
	[Cpp2IlInjected.Address(RVA = "0x50AC50", Offset = "0x509C50", VA = "0x18050AC50")]
	public string DebugDataInfo()
	{
		return null;
	}
}
