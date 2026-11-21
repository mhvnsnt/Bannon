using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CoreNet.Messaging;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003CA")]
public class NetModel : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20003CB")]
	public class QueueCheck : EventArgs
	{
		[Cpp2IlInjected.Token(Token = "0x1700019E")]
		public bool Passed
		{
			[Cpp2IlInjected.Token(Token = "0x600147C")]
			[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40")]
			[CompilerGenerated]
			get
			{
				return default(bool);
			}
			[Cpp2IlInjected.Token(Token = "0x600147D")]
			[Cpp2IlInjected.Address(RVA = "0x493B50", Offset = "0x492B50", VA = "0x180493B50")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700019F")]
		public bool IsUsed
		{
			[Cpp2IlInjected.Token(Token = "0x600147E")]
			[Cpp2IlInjected.Address(RVA = "0x493B60", Offset = "0x492B60", VA = "0x180493B60")]
			[CompilerGenerated]
			get
			{
				return default(bool);
			}
			[Cpp2IlInjected.Token(Token = "0x600147F")]
			[Cpp2IlInjected.Address(RVA = "0x493B70", Offset = "0x492B70", VA = "0x180493B70")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001480")]
		[Cpp2IlInjected.Address(RVA = "0x493B80", Offset = "0x492B80", VA = "0x180493B80")]
		public void Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001481")]
		[Cpp2IlInjected.Address(RVA = "0x493B90", Offset = "0x492B90", VA = "0x180493B90")]
		public QueueCheck()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001542")]
	private bool _Locked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001543")]
	private Dictionary<Type, NetBucket> _ItemBuckets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001544")]
	private Dictionary<Type, NetBucket> _CollectionBuckets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001545")]
	private Queue<Action> _PropagationQueue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001546")]
	private QueueCheck _queueEventArgs;

	[Cpp2IlInjected.Token(Token = "0x14000034")]
	public event Action<QueueCheck> OnMessageLockQueueCheck
	{
		[Cpp2IlInjected.Token(Token = "0x600145A")]
		[Cpp2IlInjected.Address(RVA = "0x4923E0", Offset = "0x4913E0", VA = "0x1804923E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600145B")]
		[Cpp2IlInjected.Address(RVA = "0x4924F0", Offset = "0x4914F0", VA = "0x1804924F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600145C")]
	[Cpp2IlInjected.Address(RVA = "0x492600", Offset = "0x491600", VA = "0x180492600")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600145D")]
	[Cpp2IlInjected.Address(RVA = "0xB94C00", Offset = "0xB93C00", VA = "0x180B94C00")]
	public List<T> GetCollection<T>(string key) where T : NetObject, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600145E")]
	[Cpp2IlInjected.Address(RVA = "0x492740", Offset = "0x491740", VA = "0x180492740")]
	public int GetCollectionSize(string key)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600145F")]
	[Cpp2IlInjected.Address(RVA = "0xB94ED0", Offset = "0xB93ED0", VA = "0x180B94ED0")]
	public T GetItem<T>(string key) where T : NetObject, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001460")]
	[Cpp2IlInjected.Address(RVA = "0xB95F30", Offset = "0xB94F30", VA = "0x180B95F30")]
	public void SetItem<T>(string key, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001461")]
	[Cpp2IlInjected.Address(RVA = "0xB94160", Offset = "0xB93160", VA = "0x180B94160")]
	public void Add<T>(string key, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001462")]
	[Cpp2IlInjected.Address(RVA = "0xB94420", Offset = "0xB93420", VA = "0x180B94420")]
	public void Clear<T>(string key) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001463")]
	[Cpp2IlInjected.Address(RVA = "0xB951A0", Offset = "0xB941A0", VA = "0x180B951A0")]
	public void Insert<T>(string key, int index, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001464")]
	[Cpp2IlInjected.Address(RVA = "0xB96E00", Offset = "0xB95E00", VA = "0x180B96E00")]
	public bool UpdateCollectionItem<T>(string key, T item) where T : NetObject, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001465")]
	[Cpp2IlInjected.Address(RVA = "0xB95C40", Offset = "0xB94C40", VA = "0x180B95C40")]
	public void Remove<T>(string key, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001466")]
	[Cpp2IlInjected.Address(RVA = "0xB95F00", Offset = "0xB94F00", VA = "0x180B95F00")]
	public void Remove<T>(string key, int index, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001467")]
	[Cpp2IlInjected.Address(RVA = "0xB94800", Offset = "0xB93800", VA = "0x180B94800")]
	public void Execute<T>(string key, int index, NetModelCollection<T>.Operation operation, T item) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001468")]
	[Cpp2IlInjected.Address(RVA = "0xB94AD0", Offset = "0xB93AD0", VA = "0x180B94AD0")]
	public void Execute<T>(string key, int index, NetModelCollection<T>.Operation operation, T item, NetCollectionBucket<T> bucket) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001469")]
	[Cpp2IlInjected.Address(RVA = "0xB96280", Offset = "0xB95280", VA = "0x180B96280")]
	public void Subscribe<T>(string key, NetModelItem<T>.ItemHandler handler) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146A")]
	[Cpp2IlInjected.Address(RVA = "0xB96550", Offset = "0xB95550", VA = "0x180B96550")]
	public void Subscribe<T>(string key, NetModelCollection<T>.ItemHandler addHandler, NetModelCollection<T>.ItemHandler updateHandler, NetModelCollection<T>.ItemHandler removeHandler) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146B")]
	[Cpp2IlInjected.Address(RVA = "0xB96840", Offset = "0xB95840", VA = "0x180B96840")]
	public void Unsubscribe<T>(string key, NetModelItem<T>.ItemHandler handler) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146C")]
	[Cpp2IlInjected.Address(RVA = "0xB96B10", Offset = "0xB95B10", VA = "0x180B96B10")]
	public void Unsubscribe<T>(string key, NetModelCollection<T>.ItemHandler addHandler, NetModelCollection<T>.ItemHandler updateHandler, NetModelCollection<T>.ItemHandler removeHandler) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146D")]
	[Cpp2IlInjected.Address(RVA = "0xB95A60", Offset = "0xB94A60", VA = "0x180B95A60")]
	public void RegisterCollection<T>(short code = -1) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146E")]
	[Cpp2IlInjected.Address(RVA = "0xB95B50", Offset = "0xB94B50", VA = "0x180B95B50")]
	public void RegisterItem<T>(short code = -1) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600146F")]
	[Cpp2IlInjected.Address(RVA = "0x492970", Offset = "0x491970", VA = "0x180492970")]
	public void Print()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001470")]
	[Cpp2IlInjected.Address(RVA = "0x4929F0", Offset = "0x4919F0", VA = "0x1804929F0", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001471")]
	[Cpp2IlInjected.Address(RVA = "0x3F90D0", Offset = "0x3F80D0", VA = "0x1803F90D0")]
	public void Lock()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001472")]
	[Cpp2IlInjected.Address(RVA = "0x493400", Offset = "0x492400", VA = "0x180493400")]
	public void Unlock()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001473")]
	[Cpp2IlInjected.Address(RVA = "0x493490", Offset = "0x492490", VA = "0x180493490")]
	public void ClearSyncables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001474")]
	[Cpp2IlInjected.Address(RVA = "0x493680", Offset = "0x492680", VA = "0x180493680")]
	public void PropagateSyncablesToClient(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001475")]
	[Cpp2IlInjected.Address(RVA = "0x493900", Offset = "0x492900", VA = "0x180493900")]
	private void DequeuePropagations()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001476")]
	[Cpp2IlInjected.Address(RVA = "0xB951D0", Offset = "0xB941D0", VA = "0x180B951D0")]
	private void NetCollectionMessageHandler<T>(NetCollectionMessage<T> message, NetworkConnection conn) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001477")]
	[Cpp2IlInjected.Address(RVA = "0xB95350", Offset = "0xB94350", VA = "0x180B95350")]
	private void NetItemMessageHandler<T>(NetItemMessage<T> message, NetworkConnection conn) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001478")]
	[Cpp2IlInjected.Address(RVA = "0xB954B0", Offset = "0xB944B0", VA = "0x180B954B0")]
	private bool Propagate<T>(string key, NetItemBucket<T> bucket) where T : NetObject, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001479")]
	[Cpp2IlInjected.Address(RVA = "0xB95660", Offset = "0xB94660", VA = "0x180B95660")]
	private bool Propagate<T>(string key, int index, NetModelCollection<T>.Operation operation, T item, NetCollectionBucket<T> bucket) where T : NetObject, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600147A")]
	[Cpp2IlInjected.Address(RVA = "0xB95810", Offset = "0xB94810", VA = "0x180B95810")]
	private void Register<T2, T1>(NetBucket bucket, Dictionary<Type, NetBucket> bucketDict, NetMessenger.MessageCallback<T2> handler) where T2 : MessageBase, new() where T1 : NetObject
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600147B")]
	[Cpp2IlInjected.Address(RVA = "0x493990", Offset = "0x492990", VA = "0x180493990")]
	public NetModel()
	{
	}
}
