using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Text;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000B3")]
public class JSONObject
{
	[Cpp2IlInjected.Token(Token = "0x20000B4")]
	public enum Type
	{
		[Cpp2IlInjected.Token(Token = "0x4000256")]
		NULL,
		[Cpp2IlInjected.Token(Token = "0x4000257")]
		STRING,
		[Cpp2IlInjected.Token(Token = "0x4000258")]
		NUMBER,
		[Cpp2IlInjected.Token(Token = "0x4000259")]
		OBJECT,
		[Cpp2IlInjected.Token(Token = "0x400025A")]
		ARRAY,
		[Cpp2IlInjected.Token(Token = "0x400025B")]
		BOOL,
		[Cpp2IlInjected.Token(Token = "0x400025C")]
		BAKED
	}

	[Cpp2IlInjected.Token(Token = "0x20000B5")]
	public delegate void AddJSONContents(JSONObject self);

	[Cpp2IlInjected.Token(Token = "0x20000B6")]
	public delegate void FieldNotFound(string name);

	[Cpp2IlInjected.Token(Token = "0x20000B7")]
	public delegate void GetFieldResponse(JSONObject obj);

	[Cpp2IlInjected.Token(Token = "0x20000B8")]
	[CompilerGenerated]
	private sealed class _003CBakeAsync_003Ed__98 : IEnumerable<object>, IEnumerable, IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400025D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400025E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400025F")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000260")]
		public JSONObject _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000261")]
		private IEnumerator<string> _003C_003E7__wrap1;

		[Cpp2IlInjected.Token(Token = "0x17000051")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600039F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000052")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60003A1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600039B")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CBakeAsync_003Ed__98(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600039C")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC40", Offset = "0x3EEC40", VA = "0x1803EFC40", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600039D")]
		[Cpp2IlInjected.Address(RVA = "0x3EFD10", Offset = "0x3EED10", VA = "0x1803EFD10", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600039E")]
		[Cpp2IlInjected.Address(RVA = "0x3EFF60", Offset = "0x3EEF60", VA = "0x1803EFF60")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003A0")]
		[Cpp2IlInjected.Address(RVA = "0x3EFFB0", Offset = "0x3EEFB0", VA = "0x1803EFFB0", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003A2")]
		[Cpp2IlInjected.Address(RVA = "0x3F0000", Offset = "0x3EF000", VA = "0x1803F0000", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<object> IEnumerable<object>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60003A3")]
		[Cpp2IlInjected.Address(RVA = "0x3F0000", Offset = "0x3EF000", VA = "0x1803F0000", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20000B9")]
	[CompilerGenerated]
	private sealed class _003CPrintAsync_003Ed__100 : IEnumerable<string>, IEnumerable, IEnumerator<string>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000262")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000263")]
		private string _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000264")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000265")]
		public JSONObject _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000266")]
		private bool pretty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
		[Cpp2IlInjected.Token(Token = "0x4000267")]
		public bool _003C_003E3__pretty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000268")]
		private StringBuilder _003Cbuilder_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000269")]
		private IEnumerator _003C_003E7__wrap2;

		[Cpp2IlInjected.Token(Token = "0x17000053")]
		string IEnumerator<string>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60003A8")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000054")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60003AA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60003A4")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CPrintAsync_003Ed__100(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003A5")]
		[Cpp2IlInjected.Address(RVA = "0x3F00A0", Offset = "0x3EF0A0", VA = "0x1803F00A0", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003A6")]
		[Cpp2IlInjected.Address(RVA = "0x3F0170", Offset = "0x3EF170", VA = "0x1803F0170", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60003A7")]
		[Cpp2IlInjected.Address(RVA = "0x3F0460", Offset = "0x3EF460", VA = "0x1803F0460")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003A9")]
		[Cpp2IlInjected.Address(RVA = "0x3F04C0", Offset = "0x3EF4C0", VA = "0x1803F04C0", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003AB")]
		[Cpp2IlInjected.Address(RVA = "0x3F0510", Offset = "0x3EF510", VA = "0x1803F0510", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<string> IEnumerable<string>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60003AC")]
		[Cpp2IlInjected.Address(RVA = "0x3F0510", Offset = "0x3EF510", VA = "0x1803F0510", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20000BA")]
	[CompilerGenerated]
	private sealed class _003CStringifyAsync_003Ed__103 : IEnumerable<object>, IEnumerable, IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400026A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400026B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400026C")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
		[Cpp2IlInjected.Token(Token = "0x400026D")]
		private int depth;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400026E")]
		public int _003C_003E3__depth;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400026F")]
		public JSONObject _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000270")]
		private StringBuilder builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000271")]
		public StringBuilder _003C_003E3__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4000272")]
		private bool pretty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
		[Cpp2IlInjected.Token(Token = "0x4000273")]
		public bool _003C_003E3__pretty;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
		[Cpp2IlInjected.Token(Token = "0x4000274")]
		private int _003Ci_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x4000275")]
		private IEnumerator _003C_003E7__wrap2;

		[Cpp2IlInjected.Token(Token = "0x17000055")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60003B2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000056")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60003B4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60003AD")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CStringifyAsync_003Ed__103(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003AE")]
		[Cpp2IlInjected.Address(RVA = "0x3F05B0", Offset = "0x3EF5B0", VA = "0x1803F05B0", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003AF")]
		[Cpp2IlInjected.Address(RVA = "0x3F0730", Offset = "0x3EF730", VA = "0x1803F0730", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60003B0")]
		[Cpp2IlInjected.Address(RVA = "0x3F1540", Offset = "0x3F0540", VA = "0x1803F1540")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003B1")]
		[Cpp2IlInjected.Address(RVA = "0x3F15A0", Offset = "0x3F05A0", VA = "0x1803F15A0")]
		private void _003C_003Em__Finally2()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003B3")]
		[Cpp2IlInjected.Address(RVA = "0x3F1600", Offset = "0x3F0600", VA = "0x1803F1600", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60003B5")]
		[Cpp2IlInjected.Address(RVA = "0x3F1650", Offset = "0x3F0650", VA = "0x1803F1650", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<object> IEnumerable<object>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60003B6")]
		[Cpp2IlInjected.Address(RVA = "0x3F1650", Offset = "0x3F0650", VA = "0x1803F1650", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4000248")]
	private const int MAX_DEPTH = 100;

	[Cpp2IlInjected.Token(Token = "0x4000249")]
	private const string INFINITY = "\"INFINITY\"";

	[Cpp2IlInjected.Token(Token = "0x400024A")]
	private const string NEGINFINITY = "\"NEGINFINITY\"";

	[Cpp2IlInjected.Token(Token = "0x400024B")]
	private const string NaN = "\"NaN\"";

	[Cpp2IlInjected.Token(Token = "0x400024C")]
	public static readonly char[] WHITESPACE;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400024D")]
	public Type type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400024E")]
	public List<JSONObject> list;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400024F")]
	public List<string> keys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000250")]
	public string str;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000251")]
	public float n;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000252")]
	public bool b;

	[Cpp2IlInjected.Token(Token = "0x4000253")]
	private const float maxFrameTime = 0.008f;

	[Cpp2IlInjected.Token(Token = "0x4000254")]
	private static readonly Stopwatch printWatch;

	[Cpp2IlInjected.Token(Token = "0x17000043")]
	public bool isContainer
	{
		[Cpp2IlInjected.Token(Token = "0x6000339")]
		[Cpp2IlInjected.Address(RVA = "0x3E98F0", Offset = "0x3E88F0", VA = "0x1803E98F0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000044")]
	public int Count
	{
		[Cpp2IlInjected.Token(Token = "0x600033A")]
		[Cpp2IlInjected.Address(RVA = "0x3E9910", Offset = "0x3E8910", VA = "0x1803E9910")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000045")]
	public float f
	{
		[Cpp2IlInjected.Token(Token = "0x600033B")]
		[Cpp2IlInjected.Address(RVA = "0x3E9960", Offset = "0x3E8960", VA = "0x1803E9960")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000046")]
	public static JSONObject nullJO
	{
		[Cpp2IlInjected.Token(Token = "0x600033C")]
		[Cpp2IlInjected.Address(RVA = "0x3E9970", Offset = "0x3E8970", VA = "0x1803E9970")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000047")]
	public static JSONObject obj
	{
		[Cpp2IlInjected.Token(Token = "0x600033D")]
		[Cpp2IlInjected.Address(RVA = "0x3E9A50", Offset = "0x3E8A50", VA = "0x1803E9A50")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000048")]
	public static JSONObject arr
	{
		[Cpp2IlInjected.Token(Token = "0x600033E")]
		[Cpp2IlInjected.Address(RVA = "0x3E9AA0", Offset = "0x3E8AA0", VA = "0x1803E9AA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000049")]
	public bool IsNumber
	{
		[Cpp2IlInjected.Token(Token = "0x6000355")]
		[Cpp2IlInjected.Address(RVA = "0x3EB640", Offset = "0x3EA640", VA = "0x1803EB640")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004A")]
	public bool IsNull
	{
		[Cpp2IlInjected.Token(Token = "0x6000356")]
		[Cpp2IlInjected.Address(RVA = "0x3EB650", Offset = "0x3EA650", VA = "0x1803EB650")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004B")]
	public bool IsString
	{
		[Cpp2IlInjected.Token(Token = "0x6000357")]
		[Cpp2IlInjected.Address(RVA = "0x3EB660", Offset = "0x3EA660", VA = "0x1803EB660")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004C")]
	public bool IsBool
	{
		[Cpp2IlInjected.Token(Token = "0x6000358")]
		[Cpp2IlInjected.Address(RVA = "0x3EB670", Offset = "0x3EA670", VA = "0x1803EB670")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004D")]
	public bool IsArray
	{
		[Cpp2IlInjected.Token(Token = "0x6000359")]
		[Cpp2IlInjected.Address(RVA = "0x3EB680", Offset = "0x3EA680", VA = "0x1803EB680")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004E")]
	public bool IsObject
	{
		[Cpp2IlInjected.Token(Token = "0x600035A")]
		[Cpp2IlInjected.Address(RVA = "0x3EB690", Offset = "0x3EA690", VA = "0x1803EB690")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700004F")]
	public JSONObject this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6000386")]
		[Cpp2IlInjected.Address(RVA = "0x3EF520", Offset = "0x3EE520", VA = "0x1803EF520")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000387")]
		[Cpp2IlInjected.Address(RVA = "0x3EF5B0", Offset = "0x3EE5B0", VA = "0x1803EF5B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000050")]
	public JSONObject this[string index]
	{
		[Cpp2IlInjected.Token(Token = "0x6000388")]
		[Cpp2IlInjected.Address(RVA = "0x3EF640", Offset = "0x3EE640", VA = "0x1803EF640")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000389")]
		[Cpp2IlInjected.Address(RVA = "0x3EF650", Offset = "0x3EE650", VA = "0x1803EF650")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600033F")]
	[Cpp2IlInjected.Address(RVA = "0x3E9AF0", Offset = "0x3E8AF0", VA = "0x1803E9AF0")]
	public JSONObject(Type t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000340")]
	[Cpp2IlInjected.Address(RVA = "0x3E9BE0", Offset = "0x3E8BE0", VA = "0x1803E9BE0")]
	public JSONObject(bool b)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000341")]
	[Cpp2IlInjected.Address(RVA = "0x3E9BF0", Offset = "0x3E8BF0", VA = "0x1803E9BF0")]
	public JSONObject(float f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000342")]
	[Cpp2IlInjected.Address(RVA = "0x3E9C00", Offset = "0x3E8C00", VA = "0x1803E9C00")]
	public JSONObject(Dictionary<string, string> dic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000343")]
	[Cpp2IlInjected.Address(RVA = "0x3E9F50", Offset = "0x3E8F50", VA = "0x1803E9F50")]
	public JSONObject(Dictionary<string, JSONObject> dic)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000344")]
	[Cpp2IlInjected.Address(RVA = "0x3EA200", Offset = "0x3E9200", VA = "0x1803EA200")]
	public JSONObject(AddJSONContents content)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000345")]
	[Cpp2IlInjected.Address(RVA = "0x3EA230", Offset = "0x3E9230", VA = "0x1803EA230")]
	public JSONObject(JSONObject[] objs)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000346")]
	[Cpp2IlInjected.Address(RVA = "0x3EA2C0", Offset = "0x3E92C0", VA = "0x1803EA2C0")]
	public static JSONObject StringObject(string val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000347")]
	[Cpp2IlInjected.Address(RVA = "0x3EA310", Offset = "0x3E9310", VA = "0x1803EA310")]
	public void Absorb(JSONObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000348")]
	[Cpp2IlInjected.Address(RVA = "0x3EA3E0", Offset = "0x3E93E0", VA = "0x1803EA3E0")]
	public static JSONObject Create()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000349")]
	[Cpp2IlInjected.Address(RVA = "0x3EA420", Offset = "0x3E9420", VA = "0x1803EA420")]
	public static JSONObject Create(Type t)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034A")]
	[Cpp2IlInjected.Address(RVA = "0x3EA570", Offset = "0x3E9570", VA = "0x1803EA570")]
	public static JSONObject Create(bool val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034B")]
	[Cpp2IlInjected.Address(RVA = "0x3EA5F0", Offset = "0x3E95F0", VA = "0x1803EA5F0")]
	public static JSONObject Create(float val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034C")]
	[Cpp2IlInjected.Address(RVA = "0x3EA680", Offset = "0x3E9680", VA = "0x1803EA680")]
	public static JSONObject Create(int val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034D")]
	[Cpp2IlInjected.Address(RVA = "0x3EA710", Offset = "0x3E9710", VA = "0x1803EA710")]
	public static JSONObject CreateStringObject(string val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034E")]
	[Cpp2IlInjected.Address(RVA = "0x3EA790", Offset = "0x3E9790", VA = "0x1803EA790")]
	public static JSONObject CreateBakedObject(string val)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600034F")]
	[Cpp2IlInjected.Address(RVA = "0x3EA810", Offset = "0x3E9810", VA = "0x1803EA810")]
	public static JSONObject Create(string val, int maxDepth = -2, bool storeExcessLevels = false, bool strict = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000350")]
	[Cpp2IlInjected.Address(RVA = "0x3EA8E0", Offset = "0x3E98E0", VA = "0x1803EA8E0")]
	public static JSONObject Create(AddJSONContents content)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000351")]
	[Cpp2IlInjected.Address(RVA = "0x3EA980", Offset = "0x3E9980", VA = "0x1803EA980")]
	public static JSONObject Create(Dictionary<string, string> dic)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000352")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public JSONObject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000353")]
	[Cpp2IlInjected.Address(RVA = "0x3EAD20", Offset = "0x3E9D20", VA = "0x1803EAD20")]
	public JSONObject(string str, int maxDepth = -2, bool storeExcessLevels = false, bool strict = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000354")]
	[Cpp2IlInjected.Address(RVA = "0x3EAD40", Offset = "0x3E9D40", VA = "0x1803EAD40")]
	private void Parse(string str, int maxDepth = -2, bool storeExcessLevels = false, bool strict = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600035B")]
	[Cpp2IlInjected.Address(RVA = "0x3EB6B0", Offset = "0x3EA6B0", VA = "0x1803EB6B0")]
	public void Add(bool val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600035C")]
	[Cpp2IlInjected.Address(RVA = "0x3EB7C0", Offset = "0x3EA7C0", VA = "0x1803EB7C0")]
	public void Add(float val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600035D")]
	[Cpp2IlInjected.Address(RVA = "0x3EB8E0", Offset = "0x3EA8E0", VA = "0x1803EB8E0")]
	public void Add(int val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600035E")]
	[Cpp2IlInjected.Address(RVA = "0x3EB9F0", Offset = "0x3EA9F0", VA = "0x1803EB9F0")]
	public void Add(string str)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600035F")]
	[Cpp2IlInjected.Address(RVA = "0x3EBB00", Offset = "0x3EAB00", VA = "0x1803EBB00")]
	public void Add(AddJSONContents content)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000360")]
	[Cpp2IlInjected.Address(RVA = "0x3EBC80", Offset = "0x3EAC80", VA = "0x1803EBC80")]
	public void Add(JSONObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000361")]
	[Cpp2IlInjected.Address(RVA = "0x3EBD60", Offset = "0x3EAD60", VA = "0x1803EBD60")]
	public void AddField(string name, bool val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000362")]
	[Cpp2IlInjected.Address(RVA = "0x3EC040", Offset = "0x3EB040", VA = "0x1803EC040")]
	public void AddField(string name, float val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000363")]
	[Cpp2IlInjected.Address(RVA = "0x3EC320", Offset = "0x3EB320", VA = "0x1803EC320")]
	public void AddField(string name, int val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000364")]
	[Cpp2IlInjected.Address(RVA = "0x3EC600", Offset = "0x3EB600", VA = "0x1803EC600")]
	public void AddField(string name, AddJSONContents content)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000365")]
	[Cpp2IlInjected.Address(RVA = "0x3EC940", Offset = "0x3EB940", VA = "0x1803EC940")]
	public void AddField(string name, string val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000366")]
	[Cpp2IlInjected.Address(RVA = "0x3ECC20", Offset = "0x3EBC20", VA = "0x1803ECC20")]
	public void AddField(string name, JSONObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000367")]
	[Cpp2IlInjected.Address(RVA = "0x3ECEC0", Offset = "0x3EBEC0", VA = "0x1803ECEC0")]
	public void SetField(string name, string val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000368")]
	[Cpp2IlInjected.Address(RVA = "0x3ECF40", Offset = "0x3EBF40", VA = "0x1803ECF40")]
	public void SetField(string name, bool val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000369")]
	[Cpp2IlInjected.Address(RVA = "0x3ECFC0", Offset = "0x3EBFC0", VA = "0x1803ECFC0")]
	public void SetField(string name, float val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600036A")]
	[Cpp2IlInjected.Address(RVA = "0x3ED040", Offset = "0x3EC040", VA = "0x1803ED040")]
	public void SetField(string name, int val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600036B")]
	[Cpp2IlInjected.Address(RVA = "0x3ED0C0", Offset = "0x3EC0C0", VA = "0x1803ED0C0")]
	public void SetField(string name, JSONObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600036C")]
	[Cpp2IlInjected.Address(RVA = "0x3ED3E0", Offset = "0x3EC3E0", VA = "0x1803ED3E0")]
	public void RemoveField(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600036D")]
	[Cpp2IlInjected.Address(RVA = "0x3ED500", Offset = "0x3EC500", VA = "0x1803ED500")]
	public bool GetField(bool field, string name, bool fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600036E")]
	[Cpp2IlInjected.Address(RVA = "0x3ED600", Offset = "0x3EC600", VA = "0x1803ED600")]
	public bool GetField(bool field, string name, [Optional] FieldNotFound fail)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600036F")]
	[Cpp2IlInjected.Address(RVA = "0x3ED710", Offset = "0x3EC710", VA = "0x1803ED710")]
	public bool GetField(float field, string name, float fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000370")]
	[Cpp2IlInjected.Address(RVA = "0x3ED810", Offset = "0x3EC810", VA = "0x1803ED810")]
	public bool GetField(float field, string name, [Optional] FieldNotFound fail)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000371")]
	[Cpp2IlInjected.Address(RVA = "0x3ED920", Offset = "0x3EC920", VA = "0x1803ED920")]
	public bool GetField(int field, string name, int fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000372")]
	[Cpp2IlInjected.Address(RVA = "0x3EDA20", Offset = "0x3ECA20", VA = "0x1803EDA20")]
	public bool GetField(int field, string name, [Optional] FieldNotFound fail)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000373")]
	[Cpp2IlInjected.Address(RVA = "0x3EDB30", Offset = "0x3ECB30", VA = "0x1803EDB30")]
	public bool GetField(uint field, string name, uint fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000374")]
	[Cpp2IlInjected.Address(RVA = "0x3EDC50", Offset = "0x3ECC50", VA = "0x1803EDC50")]
	public bool GetField(uint field, string name, [Optional] FieldNotFound fail)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000375")]
	[Cpp2IlInjected.Address(RVA = "0x3EDD80", Offset = "0x3ECD80", VA = "0x1803EDD80")]
	public bool GetField(string field, string name, string fallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000376")]
	[Cpp2IlInjected.Address(RVA = "0x3EDE80", Offset = "0x3ECE80", VA = "0x1803EDE80")]
	public bool GetField(string field, string name, [Optional] FieldNotFound fail)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000377")]
	[Cpp2IlInjected.Address(RVA = "0x3EDF90", Offset = "0x3ECF90", VA = "0x1803EDF90")]
	public void GetField(string name, GetFieldResponse response, [Optional] FieldNotFound fail)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000378")]
	[Cpp2IlInjected.Address(RVA = "0x3EE0A0", Offset = "0x3ED0A0", VA = "0x1803EE0A0")]
	public JSONObject GetField(string name)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000379")]
	[Cpp2IlInjected.Address(RVA = "0x3EE1E0", Offset = "0x3ED1E0", VA = "0x1803EE1E0")]
	public bool HasFields(string[] names)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600037A")]
	[Cpp2IlInjected.Address(RVA = "0x3EE2B0", Offset = "0x3ED2B0", VA = "0x1803EE2B0")]
	public bool HasField(string name)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600037B")]
	[Cpp2IlInjected.Address(RVA = "0x3EE3C0", Offset = "0x3ED3C0", VA = "0x1803EE3C0")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600037C")]
	[Cpp2IlInjected.Address(RVA = "0x3EE470", Offset = "0x3ED470", VA = "0x1803EE470")]
	public JSONObject Copy()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600037D")]
	[Cpp2IlInjected.Address(RVA = "0x3EE4E0", Offset = "0x3ED4E0", VA = "0x1803EE4E0")]
	public void Merge(JSONObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600037E")]
	[Cpp2IlInjected.Address(RVA = "0x3EE540", Offset = "0x3ED540", VA = "0x1803EE540")]
	private static void MergeRecur(JSONObject left, JSONObject right)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600037F")]
	[Cpp2IlInjected.Address(RVA = "0x3EE980", Offset = "0x3ED980", VA = "0x1803EE980")]
	public void Bake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000380")]
	[Cpp2IlInjected.Address(RVA = "0x3EE9B0", Offset = "0x3ED9B0", VA = "0x1803EE9B0")]
	[IteratorStateMachine(typeof(_003CBakeAsync_003Ed__98))]
	public IEnumerable BakeAsync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000381")]
	[Cpp2IlInjected.Address(RVA = "0x3EEA20", Offset = "0x3EDA20", VA = "0x1803EEA20")]
	public string Print(bool pretty = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000382")]
	[Cpp2IlInjected.Address(RVA = "0x3EEAF0", Offset = "0x3EDAF0", VA = "0x1803EEAF0")]
	[IteratorStateMachine(typeof(_003CPrintAsync_003Ed__100))]
	public IEnumerable<string> PrintAsync(bool pretty = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000383")]
	[Cpp2IlInjected.Address(RVA = "0x3EEB70", Offset = "0x3EDB70", VA = "0x1803EEB70")]
	[IteratorStateMachine(typeof(_003CStringifyAsync_003Ed__103))]
	private IEnumerable StringifyAsync(int depth, StringBuilder builder, bool pretty = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000384")]
	[Cpp2IlInjected.Address(RVA = "0x3EEC10", Offset = "0x3EDC10", VA = "0x1803EEC10")]
	private void Stringify(int depth, StringBuilder builder, bool pretty = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000385")]
	[Cpp2IlInjected.Address(RVA = "0x3EF300", Offset = "0x3EE300", VA = "0x1803EF300")]
	public static implicit operator WWWForm(JSONObject obj)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600038A")]
	[Cpp2IlInjected.Address(RVA = "0x3EF660", Offset = "0x3EE660", VA = "0x1803EF660", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600038B")]
	[Cpp2IlInjected.Address(RVA = "0x3EF670", Offset = "0x3EE670", VA = "0x1803EF670")]
	public string ToString(bool pretty)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600038C")]
	[Cpp2IlInjected.Address(RVA = "0x3EF680", Offset = "0x3EE680", VA = "0x1803EF680")]
	public Dictionary<string, string> ToDictionary()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600038D")]
	[Cpp2IlInjected.Address(RVA = "0x3EF9B0", Offset = "0x3EE9B0", VA = "0x1803EF9B0")]
	public static implicit operator bool(JSONObject o)
	{
		return default(bool);
	}
}
