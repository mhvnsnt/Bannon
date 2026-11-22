using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000478")]
public static class Paths
{
	[Cpp2IlInjected.Token(Token = "0x40017C9")]
	private static StringBuilder builder;

	[Cpp2IlInjected.Token(Token = "0x600191B")]
	[Cpp2IlInjected.Address(RVA = "0x4CCE90", Offset = "0x4CBE90", VA = "0x1804CCE90")]
	public static void Init(int capacity = 256, int maxCapacity = 512, bool overwrite = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600191C")]
	[Cpp2IlInjected.Address(RVA = "0x4CCF40", Offset = "0x4CBF40", VA = "0x1804CCF40")]
	public static void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600191D")]
	[Cpp2IlInjected.Address(RVA = "0x4CCF80", Offset = "0x4CBF80", VA = "0x1804CCF80")]
	public static string Make(string seg1, string seg2, [Optional] string seg3, [Optional] string seg4, [Optional] string seg5, [Optional] string seg6, [Optional] string seg7)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600191E")]
	[Cpp2IlInjected.Address(RVA = "0x4CD080", Offset = "0x4CC080", VA = "0x1804CD080")]
	public static string Make(IEnumerable<string> segs)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600191F")]
	[Cpp2IlInjected.Address(RVA = "0x4CD310", Offset = "0x4CC310", VA = "0x1804CD310")]
	public static string Make(IList<string> segs)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001920")]
	[Cpp2IlInjected.Address(RVA = "0x4CD480", Offset = "0x4CC480", VA = "0x1804CD480")]
	public static string ToAltPath(this string path)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001921")]
	[Cpp2IlInjected.Address(RVA = "0x4CD4F0", Offset = "0x4CC4F0", VA = "0x1804CD4F0")]
	public static string GetScenePath(this GameObject gameObject, bool includeSelf = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001922")]
	[Cpp2IlInjected.Address(RVA = "0x4CD6F0", Offset = "0x4CC6F0", VA = "0x1804CD6F0")]
	public static string GetAnimationPath(this GameObject gameObject)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001923")]
	[Cpp2IlInjected.Address(RVA = "0x4CDA90", Offset = "0x4CCA90", VA = "0x1804CDA90")]
	public static List<string> GetFilesInDirectoryWithFilter(string dir, string filter)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001924")]
	[Cpp2IlInjected.Address(RVA = "0x4CDC90", Offset = "0x4CCC90", VA = "0x1804CDC90")]
	private static void AppendSegment(string segment, bool appendSeparator = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001925")]
	[Cpp2IlInjected.Address(RVA = "0x4CDF00", Offset = "0x4CCF00", VA = "0x1804CDF00")]
	private static void AppendSegment(string segment, string nextSegment)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001926")]
	[Cpp2IlInjected.Address(RVA = "0x4CDF20", Offset = "0x4CCF20", VA = "0x1804CDF20")]
	private static void PrependSegment(Transform tform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001927")]
	[Cpp2IlInjected.Address(RVA = "0x4CE170", Offset = "0x4CD170", VA = "0x1804CE170")]
	private static string FinishMake()
	{
		return null;
	}
}
