using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000455")]
public static class CollectionsX
{
	[Cpp2IlInjected.Token(Token = "0x2000456")]
	public struct IndexValuePair<T>
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400174F")]
		public int index;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001750")]
		public T value;
	}

	[Cpp2IlInjected.Token(Token = "0x2000459")]
	[CompilerGenerated]
	private sealed class _003CZipWithIndices_003Ed__19<T> : IEnumerable<IndexValuePair<T>>, IEnumerable, IEnumerator<IndexValuePair<T>>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001755")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001756")]
		private IndexValuePair<T> _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001757")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001758")]
		private IEnumerable<T> enumerable;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001759")]
		public IEnumerable<T> _003C_003E3__enumerable;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400175A")]
		private int _003Cindex_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400175B")]
		private IEnumerator<T> _003C_003E7__wrap2;

		[Cpp2IlInjected.Token(Token = "0x17000200")]
		IndexValuePair<T> IEnumerator<IndexValuePair<T>>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600182F")]
			[Cpp2IlInjected.Address(RVA = "0x4F28D0", Offset = "0x4F18D0", VA = "0x1804F28D0", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return default(IndexValuePair<T>);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000201")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001831")]
			[Cpp2IlInjected.Address(RVA = "0xCC2350", Offset = "0xCC1350", VA = "0x180CC2350", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600182B")]
		[Cpp2IlInjected.Address(RVA = "0xCBF500", Offset = "0xCBE500", VA = "0x180CBF500")]
		[DebuggerHidden]
		public _003CZipWithIndices_003Ed__19(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600182C")]
		[Cpp2IlInjected.Address(RVA = "0xCBF520", Offset = "0xCBE520", VA = "0x180CBF520", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600182D")]
		[Cpp2IlInjected.Address(RVA = "0xCCA000", Offset = "0xCC9000", VA = "0x180CCA000", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600182E")]
		[Cpp2IlInjected.Address(RVA = "0xCCA200", Offset = "0xCC9200", VA = "0x180CCA200")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001830")]
		[Cpp2IlInjected.Address(RVA = "0xCCA250", Offset = "0xCC9250", VA = "0x180CCA250", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001832")]
		[Cpp2IlInjected.Address(RVA = "0xCCA2A0", Offset = "0xCC92A0", VA = "0x180CCA2A0", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<IndexValuePair<T>> IEnumerable<IndexValuePair<T>>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001833")]
		[Cpp2IlInjected.Address(RVA = "0xCC2190", Offset = "0xCC1190", VA = "0x180CC2190", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200045B")]
	[CompilerGenerated]
	private sealed class _003CAllPermutationsOf_003Ed__24<TRes, T1, T2> : IEnumerable<TRes>, IEnumerable, IEnumerator<TRes>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400175E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400175F")]
		private TRes _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001760")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001761")]
		private IEnumerable<T1> col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001762")]
		public IEnumerable<T1> _003C_003E3__col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001763")]
		private IEnumerable<T2> col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001764")]
		public IEnumerable<T2> _003C_003E3__col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001765")]
		private Func<T1, T2, TRes> generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001766")]
		public Func<T1, T2, TRes> _003C_003E3__generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001767")]
		private IEnumerator<T1> _003C_003E7__wrap1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001768")]
		private T1 _003CelemFrom1_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001769")]
		private IEnumerator<T2> _003C_003E7__wrap3;

		[Cpp2IlInjected.Token(Token = "0x17000202")]
		TRes IEnumerator<TRes>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600183C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return (TRes)null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000203")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600183E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001837")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CAllPermutationsOf_003Ed__24(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001838")]
		[Cpp2IlInjected.Address(RVA = "0xCBDA10", Offset = "0xCBCA10", VA = "0x180CBDA10", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001839")]
		[Cpp2IlInjected.Address(RVA = "0xCBDB20", Offset = "0xCBCB20", VA = "0x180CBDB20", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600183A")]
		[Cpp2IlInjected.Address(RVA = "0xCBDE80", Offset = "0xCBCE80", VA = "0x180CBDE80")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600183B")]
		[Cpp2IlInjected.Address(RVA = "0xCBDED0", Offset = "0xCBCED0", VA = "0x180CBDED0")]
		private void _003C_003Em__Finally2()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600183D")]
		[Cpp2IlInjected.Address(RVA = "0xCBDF20", Offset = "0xCBCF20", VA = "0x180CBDF20", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600183F")]
		[Cpp2IlInjected.Address(RVA = "0xCBDF70", Offset = "0xCBCF70", VA = "0x180CBDF70", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<TRes> IEnumerable<TRes>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001840")]
		[Cpp2IlInjected.Address(RVA = "0xCBE030", Offset = "0xCBD030", VA = "0x180CBE030", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200045C")]
	[CompilerGenerated]
	private sealed class _003CAllPermutationsOf_003Ed__25<TRes, T1, T2, T3> : IEnumerable<TRes>, IEnumerable, IEnumerator<TRes>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176B")]
		private TRes _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176C")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176D")]
		private IEnumerable<T1> col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176E")]
		public IEnumerable<T1> _003C_003E3__col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400176F")]
		private IEnumerable<T2> col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001770")]
		public IEnumerable<T2> _003C_003E3__col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001771")]
		private IEnumerable<T3> col3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001772")]
		public IEnumerable<T3> _003C_003E3__col3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001773")]
		private Func<T1, T2, T3, TRes> generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001774")]
		public Func<T1, T2, T3, TRes> _003C_003E3__generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001775")]
		private IEnumerator<T1> _003C_003E7__wrap1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001776")]
		private T1 _003CelemFrom1_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001777")]
		private IEnumerator<T2> _003C_003E7__wrap3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001778")]
		private T2 _003CelemFrom2_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001779")]
		private IEnumerator<T3> _003C_003E7__wrap5;

		[Cpp2IlInjected.Token(Token = "0x17000204")]
		TRes IEnumerator<TRes>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001847")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return (TRes)null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000205")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001849")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001841")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CAllPermutationsOf_003Ed__25(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001842")]
		[Cpp2IlInjected.Address(RVA = "0xCBE050", Offset = "0xCBD050", VA = "0x180CBE050", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001843")]
		[Cpp2IlInjected.Address(RVA = "0xCBE260", Offset = "0xCBD260", VA = "0x180CBE260", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001844")]
		[Cpp2IlInjected.Address(RVA = "0xCBE700", Offset = "0xCBD700", VA = "0x180CBE700")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001845")]
		[Cpp2IlInjected.Address(RVA = "0xCBE750", Offset = "0xCBD750", VA = "0x180CBE750")]
		private void _003C_003Em__Finally2()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001846")]
		[Cpp2IlInjected.Address(RVA = "0xCBE7A0", Offset = "0xCBD7A0", VA = "0x180CBE7A0")]
		private void _003C_003Em__Finally3()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001848")]
		[Cpp2IlInjected.Address(RVA = "0xCBE800", Offset = "0xCBD800", VA = "0x180CBE800", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600184A")]
		[Cpp2IlInjected.Address(RVA = "0xCBE850", Offset = "0xCBD850", VA = "0x180CBE850", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<TRes> IEnumerable<TRes>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x600184B")]
		[Cpp2IlInjected.Address(RVA = "0xCBE920", Offset = "0xCBD920", VA = "0x180CBE920", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200045D")]
	[CompilerGenerated]
	private sealed class _003CAllPermutationsOf_003Ed__26<TRes, T1, T2, T3, T4> : IEnumerable<TRes>, IEnumerable, IEnumerator<TRes>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177B")]
		private TRes _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177C")]
		private int _003C_003El__initialThreadId;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177D")]
		private IEnumerable<T1> col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177E")]
		public IEnumerable<T1> _003C_003E3__col1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400177F")]
		private IEnumerable<T2> col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001780")]
		public IEnumerable<T2> _003C_003E3__col2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001781")]
		private IEnumerable<T3> col3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001782")]
		public IEnumerable<T3> _003C_003E3__col3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001783")]
		private IEnumerable<T4> col4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001784")]
		public IEnumerable<T4> _003C_003E3__col4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001785")]
		private Func<T1, T2, T3, T4, TRes> generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001786")]
		public Func<T1, T2, T3, T4, TRes> _003C_003E3__generate;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001787")]
		private IEnumerator<T1> _003C_003E7__wrap1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001788")]
		private T1 _003CelemFrom1_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001789")]
		private IEnumerator<T2> _003C_003E7__wrap3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400178A")]
		private T2 _003CelemFrom2_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400178B")]
		private IEnumerator<T3> _003C_003E7__wrap5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400178C")]
		private T3 _003CelemFrom3_003E5__7;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400178D")]
		private IEnumerator<T4> _003C_003E7__wrap7;

		[Cpp2IlInjected.Token(Token = "0x17000206")]
		TRes IEnumerator<TRes>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001853")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
			[DebuggerHidden]
			get
			{
				return (TRes)null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000207")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001855")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "9")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600184C")]
		[Cpp2IlInjected.Address(RVA = "0x3EFC20", Offset = "0x3EEC20", VA = "0x1803EFC20")]
		[DebuggerHidden]
		public _003CAllPermutationsOf_003Ed__26(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600184D")]
		[Cpp2IlInjected.Address(RVA = "0xCBE940", Offset = "0xCBD940", VA = "0x180CBE940", Slot = "7")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600184E")]
		[Cpp2IlInjected.Address(RVA = "0xCBEC60", Offset = "0xCBDC60", VA = "0x180CBEC60", Slot = "8")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600184F")]
		[Cpp2IlInjected.Address(RVA = "0xCBF250", Offset = "0xCBE250", VA = "0x180CBF250")]
		private void _003C_003Em__Finally1()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001850")]
		[Cpp2IlInjected.Address(RVA = "0xCBF2A0", Offset = "0xCBE2A0", VA = "0x180CBF2A0")]
		private void _003C_003Em__Finally2()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001851")]
		[Cpp2IlInjected.Address(RVA = "0xCBF300", Offset = "0xCBE300", VA = "0x180CBF300")]
		private void _003C_003Em__Finally3()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001852")]
		[Cpp2IlInjected.Address(RVA = "0xCBF360", Offset = "0xCBE360", VA = "0x180CBF360")]
		private void _003C_003Em__Finally4()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001854")]
		[Cpp2IlInjected.Address(RVA = "0xCBF3C0", Offset = "0xCBE3C0", VA = "0x180CBF3C0", Slot = "10")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001856")]
		[Cpp2IlInjected.Address(RVA = "0xCBF410", Offset = "0xCBE410", VA = "0x180CBF410", Slot = "4")]
		[DebuggerHidden]
		IEnumerator<TRes> IEnumerable<TRes>.GetEnumerator()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001857")]
		[Cpp2IlInjected.Address(RVA = "0xCBF4E0", Offset = "0xCBE4E0", VA = "0x180CBF4E0", Slot = "5")]
		[DebuggerHidden]
		IEnumerator IEnumerable.GetEnumerator()
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001807")]
	[Cpp2IlInjected.Address(RVA = "0xB392C0", Offset = "0xB382C0", VA = "0x180B392C0")]
	public static T[] Generate<T>(int qty) where T : new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001808")]
	[Cpp2IlInjected.Address(RVA = "0xB39350", Offset = "0xB38350", VA = "0x180B39350")]
	public static T[] Generate<T>(int qty, T initVal)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001809")]
	[Cpp2IlInjected.Address(RVA = "0xB393C0", Offset = "0xB383C0", VA = "0x180B393C0")]
	public static List<T> GenerateList<T>(int qty) where T : new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600180A")]
	[Cpp2IlInjected.Address(RVA = "0xB39B90", Offset = "0xB38B90", VA = "0x180B39B90")]
	public static T[] Population<T>(Func<T> generator, int qty)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600180B")]
	[Cpp2IlInjected.Address(RVA = "0xB39C30", Offset = "0xB38C30", VA = "0x180B39C30")]
	public static void Remove<T>(this List<T> list, params IEnumerable<T>[] ranges)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600180C")]
	[Cpp2IlInjected.Address(RVA = "0xB394D0", Offset = "0xB384D0", VA = "0x180B394D0")]
	public static T GetValueAtWrappedOffset<T>(this IList<T> list, T member, int offset)
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x600180D")]
	[Cpp2IlInjected.Address(RVA = "0x4C3D30", Offset = "0x4C2D30", VA = "0x1804C3D30")]
	public static bool ContainsName(this IList<GameObject> enumerable, string name)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600180E")]
	[Cpp2IlInjected.Address(RVA = "0xB39020", Offset = "0xB38020", VA = "0x180B39020")]
	public static T FirstOfName<T>(this IList<T> list, string name) where T : UnityEngine.Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600180F")]
	[Cpp2IlInjected.Address(RVA = "0xB39E10", Offset = "0xB38E10", VA = "0x180B39E10")]
	public static T RemoveByName<T>(this IList<T> list, string name, bool single = true) where T : UnityEngine.Object
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001810")]
	[Cpp2IlInjected.Address(RVA = "0xB38F30", Offset = "0xB37F30", VA = "0x180B38F30")]
	public static T[] Concat<T>(params T[][] arrays)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001811")]
	[Cpp2IlInjected.Address(RVA = "0xB39120", Offset = "0xB38120", VA = "0x180B39120")]
	public static T FirstOrDefault<T>(this IList<T> source, Func<T, bool> predicate, T defaultVal)
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001812")]
	[Cpp2IlInjected.Address(RVA = "0xB3A5B0", Offset = "0xB395B0", VA = "0x180B3A5B0")]
	public static bool TryFirst<T>(this IList<T> source, Func<T, bool> predicate, T destination)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001813")]
	[Cpp2IlInjected.Address(RVA = "0x99FAB0", Offset = "0x99EAB0", VA = "0x18099FAB0")]
	public static IEnumerable<T> ConcatArgs<T>(this IEnumerable<T> collection, params T[] newMembers)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001814")]
	[Cpp2IlInjected.Address(RVA = "0xB3A080", Offset = "0xB39080", VA = "0x180B3A080")]
	public static IEnumerable<T> RemoveWithIndices<T>(this IEnumerable<T> source, IEnumerable<int> indices)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001815")]
	[Cpp2IlInjected.Address(RVA = "0x99FAB0", Offset = "0x99EAB0", VA = "0x18099FAB0")]
	public static IEnumerable<T> RemoveWithIndices<T>(this IEnumerable<T> collection, params int[] indices)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001816")]
	[Cpp2IlInjected.Address(RVA = "0xB39F60", Offset = "0xB38F60", VA = "0x180B39F60")]
	public static T[] RemoveValues<T>(this T[] array, params T[] values)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001817")]
	[Cpp2IlInjected.Address(RVA = "0xB396A0", Offset = "0xB386A0", VA = "0x180B396A0")]
	public static T[] InsertValuesAtIndices<T>(this T[] array, IDictionary<int, T[]> newMembers)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001818")]
	[Cpp2IlInjected.Address(RVA = "0xB395A0", Offset = "0xB385A0", VA = "0x180B395A0")]
	public static T[] InsertValueAtIndex<T>(this T[] array, T newMember, int newIndex = -1)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001819")]
	[Cpp2IlInjected.Address(RVA = "0xB3AB50", Offset = "0xB39B50", VA = "0x180B3AB50")]
	[IteratorStateMachine(typeof(_003CZipWithIndices_003Ed__19<>))]
	public static IEnumerable<IndexValuePair<T>> ZipWithIndices<T>(this IEnumerable<T> enumerable)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600181A")]
	[Cpp2IlInjected.Address(RVA = "0xB3A330", Offset = "0xB39330", VA = "0x180B3A330")]
	public static void SetValues<T>(this T[] array, params T[] values)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600181B")]
	[Cpp2IlInjected.Address(RVA = "0x5B52C0", Offset = "0x5B42C0", VA = "0x1805B52C0")]
	public static IEnumerable<T> Sequence<T>(params T[] elements)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600181C")]
	[Cpp2IlInjected.Address(RVA = "0xB3A440", Offset = "0xB39440", VA = "0x180B3A440")]
	public static IEnumerable<T> SimpleShuffle<T>(this IEnumerable<T> enumerable)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600181D")]
	[Cpp2IlInjected.Address(RVA = "0xB39470", Offset = "0xB38470", VA = "0x180B39470")]
	public static IEnumerator<T> GetPrecachedEnumerator<T>(this IEnumerable<T> enumerable)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600181E")]
	[Cpp2IlInjected.Address(RVA = "0xB38D40", Offset = "0xB37D40", VA = "0x180B38D40")]
	[IteratorStateMachine(typeof(_003CAllPermutationsOf_003Ed__24<, , >))]
	public static IEnumerable<TRes> AllPermutationsOf<TRes, T1, T2>(this Func<T1, T2, TRes> generate, IEnumerable<T1> col1, IEnumerable<T2> col2)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600181F")]
	[Cpp2IlInjected.Address(RVA = "0xB38DE0", Offset = "0xB37DE0", VA = "0x180B38DE0")]
	[IteratorStateMachine(typeof(_003CAllPermutationsOf_003Ed__25<, , , >))]
	public static IEnumerable<TRes> AllPermutationsOf<TRes, T1, T2, T3>(this Func<T1, T2, T3, TRes> generate, IEnumerable<T1> col1, IEnumerable<T2> col2, IEnumerable<T3> col3)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001820")]
	[Cpp2IlInjected.Address(RVA = "0xB38E80", Offset = "0xB37E80", VA = "0x180B38E80")]
	[IteratorStateMachine(typeof(_003CAllPermutationsOf_003Ed__26<, , , , >))]
	public static IEnumerable<TRes> AllPermutationsOf<TRes, T1, T2, T3, T4>(this Func<T1, T2, T3, T4, TRes> generate, IEnumerable<T1> col1, IEnumerable<T2> col2, IEnumerable<T3> col3, IEnumerable<T4> col4)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001821")]
	[Cpp2IlInjected.Address(RVA = "0xB3AA80", Offset = "0xB39A80", VA = "0x180B3AA80")]
	public static void Zip<T1, T2>(T1[] col1, T2[] col2, Action<T1, T2> zipper)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001822")]
	[Cpp2IlInjected.Address(RVA = "0xB3A750", Offset = "0xB39750", VA = "0x180B3A750")]
	public static void Zip<T1, T2>(IEnumerable<T1> col1, IEnumerable<T2> col2, Action<T1, T2> zipper)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001823")]
	[Cpp2IlInjected.Address(RVA = "0xB3A390", Offset = "0xB39390", VA = "0x180B3A390")]
	public static void ShuffleArray<T>(T[] array)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001824")]
	[Cpp2IlInjected.Address(RVA = "0xB39AF0", Offset = "0xB38AF0", VA = "0x180B39AF0")]
	public static void Order<T>(T smaller, T larger) where T : IComparable<T>
	{
	}
}
