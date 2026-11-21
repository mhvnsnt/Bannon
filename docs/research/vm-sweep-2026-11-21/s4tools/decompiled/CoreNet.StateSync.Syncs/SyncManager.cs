using System.Collections.Generic;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000418")]
public class SyncManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001626")]
	private List<BaseSync> m_BaseSyncsOnUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001627")]
	private List<BaseSync> m_BaseSyncsOnFixedUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001628")]
	private List<BaseSyncRouter> m_BaseSyncRouters;

	[Cpp2IlInjected.Token(Token = "0x4001629")]
	private static SyncManager m_Instance;

	[Cpp2IlInjected.Token(Token = "0x170001B9")]
	public static SyncManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001642")]
		[Cpp2IlInjected.Address(RVA = "0x4A8BA0", Offset = "0x4A7BA0", VA = "0x1804A8BA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600163F")]
	[Cpp2IlInjected.Address(RVA = "0x4A86D0", Offset = "0x4A76D0", VA = "0x1804A86D0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001640")]
	[Cpp2IlInjected.Address(RVA = "0x4A8710", Offset = "0x4A7710", VA = "0x1804A8710")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001641")]
	[Cpp2IlInjected.Address(RVA = "0x4A8A30", Offset = "0x4A7A30", VA = "0x1804A8A30")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001643")]
	[Cpp2IlInjected.Address(RVA = "0x4A8BE0", Offset = "0x4A7BE0", VA = "0x1804A8BE0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001644")]
	[Cpp2IlInjected.Address(RVA = "0x4A8D70", Offset = "0x4A7D70", VA = "0x1804A8D70")]
	public void AddBaseSync(BaseSync baseSync)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001645")]
	[Cpp2IlInjected.Address(RVA = "0x4A8DD0", Offset = "0x4A7DD0", VA = "0x1804A8DD0")]
	public void RemoveBaseSync(BaseSync baseSync)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001646")]
	[Cpp2IlInjected.Address(RVA = "0x4A8E40", Offset = "0x4A7E40", VA = "0x1804A8E40")]
	public void AddBaseSyncRouter(BaseSyncRouter baseSyncRouter)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001647")]
	[Cpp2IlInjected.Address(RVA = "0x4A8EE0", Offset = "0x4A7EE0", VA = "0x1804A8EE0")]
	public void RemoveBaseSyncRouter(BaseSyncRouter baseSyncRouter)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001648")]
	[Cpp2IlInjected.Address(RVA = "0x4A8F40", Offset = "0x4A7F40", VA = "0x1804A8F40")]
	public SyncManager()
	{
	}
}
