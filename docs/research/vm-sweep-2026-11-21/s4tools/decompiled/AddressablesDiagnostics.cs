using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.ResourceManagement;
using UnityEngine.ResourceManagement.AsyncOperations;

[Cpp2IlInjected.Token(Token = "0x20000F2")]
public class AddressablesDiagnostics
{
	[Cpp2IlInjected.Token(Token = "0x20000F3")]
	private class Manager
	{
		[Cpp2IlInjected.Token(Token = "0x40003D0")]
		private static Manager _instance;

		[Cpp2IlInjected.Token(Token = "0x40003D1")]
		private static readonly object _instanceLock;

		[Cpp2IlInjected.Token(Token = "0x40003D2")]
		private static readonly string[] _reportsHeaders;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40003D3")]
		private List<Session> _sessions;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40003D4")]
		private Session _activeSession;

		[Cpp2IlInjected.Token(Token = "0x6000507")]
		[Cpp2IlInjected.Address(RVA = "0x546010", Offset = "0x545010", VA = "0x180546010")]
		private Manager()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000508")]
		[Cpp2IlInjected.Address(RVA = "0x546090", Offset = "0x545090", VA = "0x180546090")]
		public static void Init()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000509")]
		[Cpp2IlInjected.Address(RVA = "0x546360", Offset = "0x545360", VA = "0x180546360")]
		public static void StartSession(string sessionName, bool shouldLogEmptySession)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050A")]
		[Cpp2IlInjected.Address(RVA = "0x5465A0", Offset = "0x5455A0", VA = "0x1805465A0")]
		public static void StopSession()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050B")]
		[Cpp2IlInjected.Address(RVA = "0x546810", Offset = "0x545810", VA = "0x180546810")]
		public static void Quit()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050C")]
		[Cpp2IlInjected.Address(RVA = "0x546B20", Offset = "0x545B20", VA = "0x180546B20")]
		private static void InitInternal()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050D")]
		[Cpp2IlInjected.Address(RVA = "0x546DE0", Offset = "0x545DE0", VA = "0x180546DE0")]
		private static void DiagnosticCallback(ResourceManager.DiagnosticEventContext context)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050E")]
		[Cpp2IlInjected.Address(RVA = "0x547190", Offset = "0x546190", VA = "0x180547190")]
		private void StartSessionInternal([Optional] string sessionName, bool shouldLogEmptySession = false)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600050F")]
		[Cpp2IlInjected.Address(RVA = "0x547290", Offset = "0x546290", VA = "0x180547290")]
		private void StopSessionInternal()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000510")]
		[Cpp2IlInjected.Address(RVA = "0x5472C0", Offset = "0x5462C0", VA = "0x1805472C0")]
		private void DiagnosticCallbackInternal(ResourceManager.DiagnosticEventContext context)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000511")]
		[Cpp2IlInjected.Address(RVA = "0x547400", Offset = "0x546400", VA = "0x180547400")]
		private void QuitInternal()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000512")]
		[Cpp2IlInjected.Address(RVA = "0x547500", Offset = "0x546500", VA = "0x180547500")]
		private void PrintGrandTotal()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000513")]
		[Cpp2IlInjected.Address(RVA = "0x5476F0", Offset = "0x5466F0", VA = "0x1805476F0")]
		private void InitReport()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20000F4")]
	private class Session
	{
		[Cpp2IlInjected.Token(Token = "0x20000F5")]
		private struct OperationData
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
			[Cpp2IlInjected.Token(Token = "0x40003DB")]
			public float StartTime;
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40003D6")]
		public float TotalWallTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40003D7")]
		public long TotalBytesDownloaded;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40003D8")]
		private string _sessionName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40003D9")]
		private float _loadingStartTime;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40003DA")]
		private Dictionary<int, OperationData> _operations;

		[Cpp2IlInjected.Token(Token = "0x1700007F")]
		public string SessionName
		{
			[Cpp2IlInjected.Token(Token = "0x6000515")]
			[Cpp2IlInjected.Address(RVA = "0x547CC0", Offset = "0x546CC0", VA = "0x180547CC0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000080")]
		public bool ShouldLogEmptySession
		{
			[Cpp2IlInjected.Token(Token = "0x6000516")]
			[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40")]
			[CompilerGenerated]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000517")]
		[Cpp2IlInjected.Address(RVA = "0x547D00", Offset = "0x546D00", VA = "0x180547D00")]
		public Session([Optional] string sessionName, bool shouldLogEmptySession = false)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000518")]
		[Cpp2IlInjected.Address(RVA = "0x547DB0", Offset = "0x546DB0", VA = "0x180547DB0")]
		public void Start()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000519")]
		[Cpp2IlInjected.Address(RVA = "0x547F50", Offset = "0x546F50", VA = "0x180547F50")]
		public void Stop()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051A")]
		[Cpp2IlInjected.Address(RVA = "0x5481A0", Offset = "0x5471A0", VA = "0x1805481A0")]
		public void PrintSummary()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051B")]
		[Cpp2IlInjected.Address(RVA = "0x548470", Offset = "0x547470", VA = "0x180548470")]
		public void OnAsyncOperationCreate(ResourceManager.DiagnosticEventContext context)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051C")]
		[Cpp2IlInjected.Address(RVA = "0x548620", Offset = "0x547620", VA = "0x180548620")]
		public void OnAsyncOperationComplete(ResourceManager.DiagnosticEventContext context)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051D")]
		[Cpp2IlInjected.Address(RVA = "0x548D80", Offset = "0x547D80", VA = "0x180548D80")]
		private void CalculateTimeStats(int key, [Out] float selfTime)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051E")]
		[Cpp2IlInjected.Address(RVA = "0x548EE0", Offset = "0x547EE0", VA = "0x180548EE0")]
		private void CalculateSizeStats(DownloadStatus downloadStatus, [Out] long bytesDownloaded)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600051F")]
		[Cpp2IlInjected.Address(RVA = "0x548EF0", Offset = "0x547EF0", VA = "0x180548EF0")]
		private static string BytesToString(long byteCount)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000520")]
		[Cpp2IlInjected.Address(RVA = "0x549360", Offset = "0x548360", VA = "0x180549360")]
		private void WriteToReport(string assetBundleName, string status, string sessionName, string time, string downloadedSize)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40003CC")]
	public const string LOG_PREFIX = "[AddressablesDiagnostics]";

	[Cpp2IlInjected.Token(Token = "0x40003CD")]
	public static bool VerboseLogging;

	[Cpp2IlInjected.Token(Token = "0x40003CE")]
	public static bool ReportLogging;

	[Cpp2IlInjected.Token(Token = "0x40003CF")]
	private static bool _enabled;

	[Cpp2IlInjected.Token(Token = "0x1700007C")]
	public static bool Enabled
	{
		[Cpp2IlInjected.Token(Token = "0x60004FE")]
		[Cpp2IlInjected.Address(RVA = "0x545CD0", Offset = "0x544CD0", VA = "0x180545CD0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004FF")]
		[Cpp2IlInjected.Address(RVA = "0x545D20", Offset = "0x544D20", VA = "0x180545D20")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700007D")]
	private static string ReportsDirectory
	{
		[Cpp2IlInjected.Token(Token = "0x6000503")]
		[Cpp2IlInjected.Address(RVA = "0x545EE0", Offset = "0x544EE0", VA = "0x180545EE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700007E")]
	private static string ReportFilePath
	{
		[Cpp2IlInjected.Token(Token = "0x6000504")]
		[Cpp2IlInjected.Address(RVA = "0x545F60", Offset = "0x544F60", VA = "0x180545F60")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000500")]
	[Cpp2IlInjected.Address(RVA = "0x545DF0", Offset = "0x544DF0", VA = "0x180545DF0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.BeforeSceneLoad)]
	private static void RuntimeInitializeOnLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000501")]
	[Cpp2IlInjected.Address(RVA = "0x545E40", Offset = "0x544E40", VA = "0x180545E40")]
	public static void StartSession(string sessionName, bool shouldLogEmptySession = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000502")]
	[Cpp2IlInjected.Address(RVA = "0x545EA0", Offset = "0x544EA0", VA = "0x180545EA0")]
	public static void StopSession()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000505")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public AddressablesDiagnostics()
	{
	}
}
