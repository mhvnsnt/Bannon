using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000479")]
public static class Serializer
{
	[Cpp2IlInjected.Token(Token = "0x200047A")]
	private class ColorConstructor : IExternalConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x6001965")]
		[Cpp2IlInjected.Address(RVA = "0x4DBB50", Offset = "0x4DAB50", VA = "0x1804DBB50", Slot = "4")]
		public void Deconstruct(object obj, Type type, BinaryWriter writer)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001966")]
		[Cpp2IlInjected.Address(RVA = "0x4DBC30", Offset = "0x4DAC30", VA = "0x1804DBC30", Slot = "5")]
		public object Reconstruct(Type type, BinaryReader reader)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001967")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ColorConstructor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200047B")]
	private class Vector3Constructor : IExternalConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x6001968")]
		[Cpp2IlInjected.Address(RVA = "0x4DBD20", Offset = "0x4DAD20", VA = "0x1804DBD20", Slot = "4")]
		public void Deconstruct(object obj, Type type, BinaryWriter writer)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001969")]
		[Cpp2IlInjected.Address(RVA = "0x4DBDF0", Offset = "0x4DADF0", VA = "0x1804DBDF0", Slot = "5")]
		public object Reconstruct(Type type, BinaryReader reader)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x600196A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public Vector3Constructor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200047C")]
	private class Vector2Constructor : IExternalConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x600196B")]
		[Cpp2IlInjected.Address(RVA = "0x4DBEC0", Offset = "0x4DAEC0", VA = "0x1804DBEC0", Slot = "4")]
		public void Deconstruct(object obj, Type type, BinaryWriter writer)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600196C")]
		[Cpp2IlInjected.Address(RVA = "0x4DBF70", Offset = "0x4DAF70", VA = "0x1804DBF70", Slot = "5")]
		public object Reconstruct(Type type, BinaryReader reader)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x600196D")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public Vector2Constructor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200047D")]
	private class NameSorter : IComparer<KeyValuePair<string, int>>
	{
		[Cpp2IlInjected.Token(Token = "0x600196E")]
		[Cpp2IlInjected.Address(RVA = "0x4DC000", Offset = "0x4DB000", VA = "0x1804DC000", Slot = "4")]
		public int Compare(KeyValuePair<string, int> x, KeyValuePair<string, int> y)
		{
			return default(int);
		}

		[Cpp2IlInjected.Token(Token = "0x600196F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public NameSorter()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200047E")]
	[AttributeUsage(AttributeTargets.Class | AttributeTargets.Struct)]
	public class ExcludeAllFields : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001970")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ExcludeAllFields()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200047F")]
	[AttributeUsage(AttributeTargets.Class | AttributeTargets.Struct)]
	public class ExcludeAllFieldsFromAssignablesTo : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001971")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ExcludeAllFieldsFromAssignablesTo()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000480")]
	[AttributeUsage(AttributeTargets.Class | AttributeTargets.Struct)]
	public class ExcludeAssignablesTo : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001972")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ExcludeAssignablesTo()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000481")]
	[AttributeUsage(AttributeTargets.Class | AttributeTargets.Struct | AttributeTargets.Property | AttributeTargets.Field)]
	public class Exclude : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001973")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public Exclude()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000482")]
	[AttributeUsage(AttributeTargets.Class)]
	public class ExcludeEnabled : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001974")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ExcludeEnabled()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000483")]
	[AttributeUsage(AttributeTargets.Class | AttributeTargets.Struct)]
	public abstract class ExternalConstructor : Attribute, IExternalConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x6001975")]
		[Cpp2IlInjected.Address(Slot = "9")]
		public abstract void Deconstruct(object obj, Type type, BinaryWriter writer);

		[Cpp2IlInjected.Token(Token = "0x6001976")]
		[Cpp2IlInjected.Address(Slot = "10")]
		public abstract object Reconstruct(Type type, BinaryReader reader);

		[Cpp2IlInjected.Token(Token = "0x6001977")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		protected ExternalConstructor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000484")]
	[AttributeUsage(AttributeTargets.Class)]
	public abstract class ExternalResourceAcquisitor : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x6001978")]
		[Cpp2IlInjected.Address(Slot = "7")]
		public abstract void Deacquire(ScriptableResource obj, Type type, BinaryWriter writer);

		[Cpp2IlInjected.Token(Token = "0x6001979")]
		[Cpp2IlInjected.Address(Slot = "8")]
		public abstract ScriptableResource Reacquire(string path, Type type, BinaryReader reader);

		[Cpp2IlInjected.Token(Token = "0x600197A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		protected ExternalResourceAcquisitor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000485")]
	[AttributeUsage(AttributeTargets.Class)]
	public abstract class ExternalPrefabReacquisitor : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x600197B")]
		[Cpp2IlInjected.Address(Slot = "7")]
		public abstract void Deacquire(Serializer_Prefab instance, BinaryWriter writer);

		[Cpp2IlInjected.Token(Token = "0x600197C")]
		[Cpp2IlInjected.Address(Slot = "8")]
		public abstract GameObject Reacquire(string path, BinaryReader reader);

		[Cpp2IlInjected.Token(Token = "0x600197D")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		protected ExternalPrefabReacquisitor()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000486")]
	[AttributeUsage(AttributeTargets.Field)]
	public class StaticMemberLimit : Attribute
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40017E9")]
		public int limit;

		[Cpp2IlInjected.Token(Token = "0x600197E")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		public StaticMemberLimit(int limit)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000487")]
	[AttributeUsage(AttributeTargets.Field)]
	public class DynamicMemberLimit : Attribute
	{
		[Cpp2IlInjected.Token(Token = "0x600197F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public DynamicMemberLimit()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000488")]
	public interface ISelfConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x6001980")]
		[Cpp2IlInjected.Address(Slot = "0")]
		void Deconstruct(BinaryWriter writer);
	}

	[Cpp2IlInjected.Token(Token = "0x2000489")]
	public interface IExternalConstructor
	{
		[Cpp2IlInjected.Token(Token = "0x6001981")]
		[Cpp2IlInjected.Address(Slot = "0")]
		void Deconstruct(object obj, Type type, BinaryWriter writer);

		[Cpp2IlInjected.Token(Token = "0x6001982")]
		[Cpp2IlInjected.Address(Slot = "1")]
		object Reconstruct(Type type, BinaryReader reader);
	}

	[Cpp2IlInjected.Token(Token = "0x200048A")]
	public interface IMemberSink
	{
		[Cpp2IlInjected.Token(Token = "0x17000215")]
		string this[string name]
		{
			[Cpp2IlInjected.Token(Token = "0x6001983")]
			[Cpp2IlInjected.Address(Slot = "0")]
			set;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200048B")]
	public interface IMemberSource
	{
		[Cpp2IlInjected.Token(Token = "0x17000216")]
		object this[string name]
		{
			[Cpp2IlInjected.Token(Token = "0x6001984")]
			[Cpp2IlInjected.Address(Slot = "0")]
			get;
		}

		[Cpp2IlInjected.Token(Token = "0x6001985")]
		[Cpp2IlInjected.Address(Slot = "1")]
		bool TryGet<T>(string name, T val);

		[Cpp2IlInjected.Token(Token = "0x6001986")]
		[Cpp2IlInjected.Address(Slot = "2")]
		T Get<T>(string name);
	}

	[Cpp2IlInjected.Token(Token = "0x200048C")]
	public interface ISelfComposer
	{
		[Cpp2IlInjected.Token(Token = "0x6001987")]
		[Cpp2IlInjected.Address(Slot = "0")]
		void Decompose(IMemberSink members);

		[Cpp2IlInjected.Token(Token = "0x6001988")]
		[Cpp2IlInjected.Address(Slot = "1")]
		void Recompose(IMemberSource members);
	}

	[Cpp2IlInjected.Token(Token = "0x200048D")]
	public interface IMemberLimiter
	{
		[Cpp2IlInjected.Token(Token = "0x6001989")]
		[Cpp2IlInjected.Address(Slot = "0")]
		int GetMemberLimit(string fieldName);
	}

	[Cpp2IlInjected.Token(Token = "0x200048E")]
	private struct DeconstructedObject
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40017EA")]
		public object obj;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40017EB")]
		public Type type;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40017EC")]
		public byte hint;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40017ED")]
		public int memIdx;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40017EE")]
		public int memQty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x40017EF")]
		public int size;
	}

	[Cpp2IlInjected.Token(Token = "0x200048F")]
	private static class Hint
	{
		[Cpp2IlInjected.Token(Token = "0x40017F0")]
		public const byte None = 0;

		[Cpp2IlInjected.Token(Token = "0x40017F1")]
		public const byte String = 1;

		[Cpp2IlInjected.Token(Token = "0x40017F2")]
		public const byte Enum = 2;

		[Cpp2IlInjected.Token(Token = "0x40017F3")]
		public const byte Resource = 3;

		[Cpp2IlInjected.Token(Token = "0x40017F4")]
		public const byte Type = 4;

		[Cpp2IlInjected.Token(Token = "0x40017F5")]
		public const byte FieldInfo = 5;

		[Cpp2IlInjected.Token(Token = "0x40017F6")]
		public const byte Buffer = 6;

		[Cpp2IlInjected.Token(Token = "0x40017F7")]
		public const byte GameObject = 7;

		[Cpp2IlInjected.Token(Token = "0x40017F8")]
		public const byte Component = 8;

		[Cpp2IlInjected.Token(Token = "0x40017F9")]
		public const byte List = 9;

		[Cpp2IlInjected.Token(Token = "0x40017FA")]
		public const byte Dictionary = 10;
	}

	[Cpp2IlInjected.Token(Token = "0x2000490")]
	private struct DeconstructedPrefab
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40017FB")]
		public byte order;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40017FC")]
		public Serializer_Prefab instance;
	}

	[Cpp2IlInjected.Token(Token = "0x2000491")]
	private struct DeconstructedMember
	{
		[StructLayout(2)]
		[Cpp2IlInjected.Token(Token = "0x2000492")]
		public struct Value
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
			[Cpp2IlInjected.Token(Token = "0x4001800")]
			public byte typeCode;

			[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
			[Cpp2IlInjected.Token(Token = "0x4001801")]
			public bool custom;

			[Cpp2IlInjected.FieldOffset(Offset = "0x1")]
			[Cpp2IlInjected.Token(Token = "0x4001802")]
			public int index;

			[Cpp2IlInjected.FieldOffset(Offset = "0x1")]
			[Cpp2IlInjected.Token(Token = "0x4001803")]
			public primitive prim;
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40017FD")]
		public string name;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40017FE")]
		public Value key;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40017FF")]
		public Value val;
	}

	[Cpp2IlInjected.Token(Token = "0x2000493")]
	private class CustomMemberBuffer : IMemberSink, IMemberSource
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001804")]
		public Dictionary<string, object> members;

		[Cpp2IlInjected.Token(Token = "0x17000217")]
		public object this[string name]
		{
			[Cpp2IlInjected.Token(Token = "0x600198B")]
			[Cpp2IlInjected.Address(RVA = "0x4DC0D0", Offset = "0x4DB0D0", VA = "0x1804DC0D0", Slot = "5")]
			get
			{
				return null;
			}
			[Cpp2IlInjected.Token(Token = "0x600198A")]
			[Cpp2IlInjected.Address(RVA = "0x4DC050", Offset = "0x4DB050", VA = "0x1804DC050", Slot = "4")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600198C")]
		[Cpp2IlInjected.Address(RVA = "0xBF2F90", Offset = "0xBF1F90", VA = "0x180BF2F90", Slot = "6")]
		public bool TryGet<T>(string name, T val)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600198D")]
		[Cpp2IlInjected.Address(RVA = "0xBF2EE0", Offset = "0xBF1EE0", VA = "0x180BF2EE0", Slot = "7")]
		public T Get<T>(string name)
		{
			return (T)null;
		}

		[Cpp2IlInjected.Token(Token = "0x600198E")]
		[Cpp2IlInjected.Address(RVA = "0x4DC130", Offset = "0x4DB130", VA = "0x1804DC130")]
		public CustomMemberBuffer()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40017CA")]
	private static int retentions;

	[Cpp2IlInjected.Token(Token = "0x40017CB")]
	private const int initialObjectCapacity = 65536;

	[Cpp2IlInjected.Token(Token = "0x40017CC")]
	private const int initialMemberCapacity = 524288;

	[Cpp2IlInjected.Token(Token = "0x40017CD")]
	private const int initialParsedPrefabCapacity = 128;

	[Cpp2IlInjected.Token(Token = "0x40017CE")]
	private const int initialBufferBufferSize = 2048;

	[Cpp2IlInjected.Token(Token = "0x40017CF")]
	private const int nullValue = -1;

	[Cpp2IlInjected.Token(Token = "0x40017D0")]
	private const int excluded = -2;

	[Cpp2IlInjected.Token(Token = "0x40017D1")]
	private static DeconstructedObject[] deconObjs;

	[Cpp2IlInjected.Token(Token = "0x40017D2")]
	private static int objQty;

	[Cpp2IlInjected.Token(Token = "0x40017D3")]
	private static int memQty;

	[Cpp2IlInjected.Token(Token = "0x40017D4")]
	private static int prefabQty;

	[Cpp2IlInjected.Token(Token = "0x40017D5")]
	private static Dictionary<object, int> deconObjIdxs;

	[Cpp2IlInjected.Token(Token = "0x40017D6")]
	private static DeconstructedPrefab[] deconPrefabs;

	[Cpp2IlInjected.Token(Token = "0x40017D7")]
	private static DeconstructedMember[] deconMems;

	[Cpp2IlInjected.Token(Token = "0x40017D8")]
	private static CustomMemberBuffer customMemberBuffer;

	[Cpp2IlInjected.Token(Token = "0x40017D9")]
	private static object[] constrParams;

	[Cpp2IlInjected.Token(Token = "0x40017DA")]
	private static byte[] bufferBuffer;

	[Cpp2IlInjected.Token(Token = "0x40017DB")]
	private static Dictionary<Type, FieldInfo[]> fieldCache;

	[Cpp2IlInjected.Token(Token = "0x40017DC")]
	private static List<FieldInfo> fieldBuffer;

	[Cpp2IlInjected.Token(Token = "0x40017DD")]
	private static Dictionary<Type, IExternalConstructor> extraExternalConstructor;

	[Cpp2IlInjected.Token(Token = "0x40017DE")]
	private static List<Type> extraExcludeAllFields;

	[Cpp2IlInjected.Token(Token = "0x40017DF")]
	private static List<Type> extraExcludeAllFieldsFromAssignablesTo;

	[Cpp2IlInjected.Token(Token = "0x40017E0")]
	private static List<Type> extraExclude;

	[Cpp2IlInjected.Token(Token = "0x40017E1")]
	private static List<Type> extraExcludeAssignablesTo;

	[Cpp2IlInjected.Token(Token = "0x40017E2")]
	private static List<Serializer_Prefab> prefabCompBuffer;

	[Cpp2IlInjected.Token(Token = "0x40017E3")]
	private const bool logByDefault = false;

	[Cpp2IlInjected.Token(Token = "0x40017E4")]
	private static TextWriter debugLog;

	[Cpp2IlInjected.Token(Token = "0x40017E5")]
	private static Stack<string> logStack;

	[Cpp2IlInjected.Token(Token = "0x40017E6")]
	private static string logFolderPath;

	[Cpp2IlInjected.Token(Token = "0x40017E7")]
	private static int mainThreadID;

	[Cpp2IlInjected.Token(Token = "0x40017E8")]
	private static Dictionary<Type, int> instanceCounts;

	[Cpp2IlInjected.Token(Token = "0x17000214")]
	public static bool initialised
	{
		[Cpp2IlInjected.Token(Token = "0x6001928")]
		[Cpp2IlInjected.Address(RVA = "0x4CE200", Offset = "0x4CD200", VA = "0x1804CE200")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001929")]
	[Cpp2IlInjected.Address(RVA = "0x4CE260", Offset = "0x4CD260", VA = "0x1804CE260")]
	public static void Retain(bool silent = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600192A")]
	[Cpp2IlInjected.Address(RVA = "0x4CED80", Offset = "0x4CDD80", VA = "0x1804CED80")]
	public static void Release(bool silent = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600192B")]
	[Cpp2IlInjected.Address(RVA = "0x4CEFC0", Offset = "0x4CDFC0", VA = "0x1804CEFC0")]
	public static void SerializeToStream(object obj, Stream output, bool log = false, [Optional] string overrideLogPath)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600192C")]
	[Cpp2IlInjected.Address(RVA = "0x4CF520", Offset = "0x4CE520", VA = "0x1804CF520")]
	public static void SerializeToFile(object obj, string path, bool log = false, [Optional] string overrideLogPath)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600192D")]
	[Cpp2IlInjected.Address(RVA = "0x4CF650", Offset = "0x4CE650", VA = "0x1804CF650")]
	public static byte[] SerializeToMemory(object obj, int capacity = -1, bool log = false, [Optional] string overrideLogPath)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600192E")]
	[Cpp2IlInjected.Address(RVA = "0x4CF830", Offset = "0x4CE830", VA = "0x1804CF830")]
	public static int SerializeToMemory(object obj, byte[] memory, bool clearRemainder = true, int startIndex = 0, int count = -1, bool log = false, [Optional] string overrideLogPath)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600192F")]
	[Cpp2IlInjected.Address(RVA = "0xBC5930", Offset = "0xBC4930", VA = "0x180BC5930")]
	public static T DeserialiseFromStream<T>(Stream input, bool log = false, [Optional] string overrideLogPath) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001930")]
	[Cpp2IlInjected.Address(RVA = "0xBC56B0", Offset = "0xBC46B0", VA = "0x180BC56B0")]
	public static T DeserialiseFromFile<T>(string path, bool log = false, [Optional] string overrideLogPath) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001931")]
	[Cpp2IlInjected.Address(RVA = "0xBC57B0", Offset = "0xBC47B0", VA = "0x180BC57B0")]
	public static T DeserialiseFromMemory<T>(byte[] memory, int startIndex = 0, int byteCount = -1, bool log = false, [Optional] string overrideLogPath) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001932")]
	[Cpp2IlInjected.Address(RVA = "0xBC55C0", Offset = "0xBC45C0", VA = "0x180BC55C0")]
	public static void AddExternalConstructor<T>(IExternalConstructor constructor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001933")]
	[Cpp2IlInjected.Address(RVA = "0xBC62A0", Offset = "0xBC52A0", VA = "0x180BC62A0")]
	public static void RemoveExternalConstructor<T>(IExternalConstructor constructor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001934")]
	[Cpp2IlInjected.Address(RVA = "0xBC5440", Offset = "0xBC4440", VA = "0x180BC5440")]
	public static void AddExcludeAllFields<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001935")]
	[Cpp2IlInjected.Address(RVA = "0xBC6120", Offset = "0xBC5120", VA = "0x180BC6120")]
	public static void RemoveExcludeAllFields<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001936")]
	[Cpp2IlInjected.Address(RVA = "0xBC5380", Offset = "0xBC4380", VA = "0x180BC5380")]
	public static void AddExclude<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001937")]
	[Cpp2IlInjected.Address(RVA = "0xBC6060", Offset = "0xBC5060", VA = "0x180BC6060")]
	public static void RemoveExclude<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001938")]
	[Cpp2IlInjected.Address(RVA = "0xBC5500", Offset = "0xBC4500", VA = "0x180BC5500")]
	public static void AddExcludeAssignablesTo<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001939")]
	[Cpp2IlInjected.Address(RVA = "0xBC61E0", Offset = "0xBC51E0", VA = "0x180BC61E0")]
	public static void RemoveExcludeAssignablesTo<T>()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600193A")]
	[Cpp2IlInjected.Address(RVA = "0x4CFA00", Offset = "0x4CEA00", VA = "0x1804CFA00")]
	public static FieldInfo[] GetIncludedFields(this Type type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600193B")]
	[Cpp2IlInjected.Address(RVA = "0x4CFFB0", Offset = "0x4CEFB0", VA = "0x1804CFFB0")]
	private static void ValidateObjectCap(int reqIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600193C")]
	[Cpp2IlInjected.Address(RVA = "0x4D02C0", Offset = "0x4CF2C0", VA = "0x1804D02C0")]
	private static void ValidateMemberCap(int reqIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600193D")]
	[Cpp2IlInjected.Address(RVA = "0x4D05D0", Offset = "0x4CF5D0", VA = "0x1804D05D0")]
	private static void ValidatePrefabCap(int reqIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600193E")]
	[Cpp2IlInjected.Address(RVA = "0x4D08E0", Offset = "0x4CF8E0", VA = "0x1804D08E0")]
	private static int Deconstruct(object obj, int referrerIdx, int memLimit = int.MaxValue)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600193F")]
	[Cpp2IlInjected.Address(RVA = "0x4D2690", Offset = "0x4D1690", VA = "0x1804D2690")]
	public static bool ExcludedBySerializer(this Type type)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001940")]
	[Cpp2IlInjected.Address(RVA = "0x4D2AA0", Offset = "0x4D1AA0", VA = "0x1804D2AA0")]
	private static void QueryFields(int objIdx, [Out] FieldInfo[] fields)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001941")]
	[Cpp2IlInjected.Address(RVA = "0x4D2C00", Offset = "0x4D1C00", VA = "0x1804D2C00")]
	private static void DeconstructFields(int objIdx, int startmi, FieldInfo[] fields)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001942")]
	[Cpp2IlInjected.Address(RVA = "0x4D2FB0", Offset = "0x4D1FB0", VA = "0x1804D2FB0")]
	private static void DeconstructMemberValue(object val, int objIdx, DeconstructedMember.Value deconVal, int memLimit = int.MaxValue)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001943")]
	[Cpp2IlInjected.Address(RVA = "0x4D31D0", Offset = "0x4D21D0", VA = "0x1804D31D0")]
	private static void TryDeconstructPrefab(GameObject go, Component comp, int runningPrefabIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001944")]
	[Cpp2IlInjected.Address(RVA = "0x4D36E0", Offset = "0x4D26E0", VA = "0x1804D36E0")]
	private static void StartLogging(Type type, bool serialising, string path)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001945")]
	[Cpp2IlInjected.Address(RVA = "0x4D3C70", Offset = "0x4D2C70", VA = "0x1804D3C70")]
	private static void LogDeconstructionStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001946")]
	[Cpp2IlInjected.Address(RVA = "0x4D3D50", Offset = "0x4D2D50", VA = "0x1804D3D50")]
	private static void LogObjectDeconstruct(int idx, int ownerIdx, int limit, int prefabQty)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001947")]
	[Cpp2IlInjected.Address(RVA = "0x4D4F50", Offset = "0x4D3F50", VA = "0x1804D4F50")]
	private static void LogPrimParse(string fieldName, DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001948")]
	[Cpp2IlInjected.Address(RVA = "0x4D4FC0", Offset = "0x4D3FC0", VA = "0x1804D4FC0")]
	private static void LogPrimParse(DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001949")]
	[Cpp2IlInjected.Address(RVA = "0x4D5440", Offset = "0x4D4440", VA = "0x1804D5440")]
	private static void LogPushMember(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194A")]
	[Cpp2IlInjected.Address(RVA = "0x4D5510", Offset = "0x4D4510", VA = "0x1804D5510")]
	private static void LogPushMemberParse(int idx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194B")]
	[Cpp2IlInjected.Address(RVA = "0x4D5600", Offset = "0x4D4600", VA = "0x1804D5600")]
	private static void LogPushMemberParse(bool key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194C")]
	[Cpp2IlInjected.Address(RVA = "0x4D56D0", Offset = "0x4D46D0", VA = "0x1804D56D0")]
	private static void LogPopMember()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194D")]
	[Cpp2IlInjected.Address(RVA = "0x4D5770", Offset = "0x4D4770", VA = "0x1804D5770")]
	private static void LogPrefabReadWriteStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194E")]
	[Cpp2IlInjected.Address(RVA = "0x4D5880", Offset = "0x4D4880", VA = "0x1804D5880")]
	private static void LogPrefabReadWrite(long pos, string prefabPath, string parentPath, string name, Vector3 position, [Optional] Exception exc)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600194F")]
	[Cpp2IlInjected.Address(RVA = "0x4D5B80", Offset = "0x4D4B80", VA = "0x1804D5B80")]
	private static void LogObjectReadWriteStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001950")]
	[Cpp2IlInjected.Address(RVA = "0x4D5CA0", Offset = "0x4D4CA0", VA = "0x1804D5CA0")]
	private static void LogObjectReadWrite(long pos, int idx, Type type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001951")]
	[Cpp2IlInjected.Address(RVA = "0x4D6060", Offset = "0x4D5060", VA = "0x1804D6060")]
	private static void LogListMemberReadWrite(long pos, int mi, DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001952")]
	[Cpp2IlInjected.Address(RVA = "0x4D61A0", Offset = "0x4D51A0", VA = "0x1804D61A0")]
	private static void LogDictMemberReadWrite(long pos, DeconstructedMember.Value keyRec, DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001953")]
	[Cpp2IlInjected.Address(RVA = "0x4D6320", Offset = "0x4D5320", VA = "0x1804D6320")]
	private static void LogRegularMemberReadWrite(long pos, string name, DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001954")]
	[Cpp2IlInjected.Address(RVA = "0x4D6540", Offset = "0x4D5540", VA = "0x1804D6540")]
	private static void LogMemberReadWrite(DeconstructedMember.Value valRec)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001955")]
	[Cpp2IlInjected.Address(RVA = "0x4D67C0", Offset = "0x4D57C0", VA = "0x1804D67C0")]
	private static void LogFailedReacquisition(Type type, string path, int idx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001956")]
	[Cpp2IlInjected.Address(RVA = "0x4D69E0", Offset = "0x4D59E0", VA = "0x1804D69E0")]
	private static void LogFailedReconstruction(Type type, int idx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001957")]
	[Cpp2IlInjected.Address(RVA = "0x4D6B80", Offset = "0x4D5B80", VA = "0x1804D6B80")]
	private static void LogException(Exception exc, int idx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001958")]
	[Cpp2IlInjected.Address(RVA = "0x4D6CA0", Offset = "0x4D5CA0", VA = "0x1804D6CA0")]
	private static void EndLogging(string overrideLogPath)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001959")]
	[Cpp2IlInjected.Address(RVA = "0x4D7380", Offset = "0x4D6380", VA = "0x1804D7380")]
	[Conditional("CS_DEBUG")]
	[Conditional("ENABLE_PROFILER")]
	private static void PushProfile(string title)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195A")]
	[Cpp2IlInjected.Address(RVA = "0x4D7420", Offset = "0x4D6420", VA = "0x1804D7420")]
	[Conditional("CS_DEBUG")]
	[Conditional("ENABLE_PROFILER")]
	private static void PopProfile()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195B")]
	[Cpp2IlInjected.Address(RVA = "0x4D74C0", Offset = "0x4D64C0", VA = "0x1804D74C0")]
	private static void ReadPrefab(BinaryReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195C")]
	[Cpp2IlInjected.Address(RVA = "0x4D7C50", Offset = "0x4D6C50", VA = "0x1804D7C50")]
	private static void ReadObject(BinaryReader reader, DeconstructedObject record, int objIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195D")]
	[Cpp2IlInjected.Address(RVA = "0x4D9080", Offset = "0x4D8080", VA = "0x1804D9080")]
	private static void ReadMemberValue(BinaryReader reader, DeconstructedMember.Value val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195E")]
	[Cpp2IlInjected.Address(RVA = "0x4D92E0", Offset = "0x4D82E0", VA = "0x1804D92E0")]
	private static void ReconstructMembers(BinaryReader reader, DeconstructedObject record)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600195F")]
	[Cpp2IlInjected.Address(RVA = "0x4D9C20", Offset = "0x4D8C20", VA = "0x1804D9C20")]
	private static void SelfRecompose(BinaryReader reader, int idx, DeconstructedObject record)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001960")]
	[Cpp2IlInjected.Address(RVA = "0x4D9EC0", Offset = "0x4D8EC0", VA = "0x1804D9EC0")]
	private static bool ReconstructMemberValue(DeconstructedMember.Value decon, [Out] object val)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001961")]
	[Cpp2IlInjected.Address(RVA = "0x4D9FA0", Offset = "0x4D8FA0", VA = "0x1804D9FA0")]
	private static bool WritePrefabs(BinaryWriter writer, byte order, int prefabQty)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001962")]
	[Cpp2IlInjected.Address(RVA = "0x4DA590", Offset = "0x4D9590", VA = "0x1804DA590")]
	private static void WriteObject(BinaryWriter writer, int idx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001963")]
	[Cpp2IlInjected.Address(RVA = "0x4DB830", Offset = "0x4DA830", VA = "0x1804DB830")]
	private static void WriteMemberValue(BinaryWriter writer, DeconstructedMember.Value val)
	{
	}
}
