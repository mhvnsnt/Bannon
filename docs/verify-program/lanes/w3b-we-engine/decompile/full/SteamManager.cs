using System;
using System.Text;
using AOT;
using Steamworks;
using UnityEngine;

[DisallowMultipleComponent]
public class SteamManager : MonoBehaviour
{
	protected static bool GIPGBMFFCAH;

	protected static SteamManager GBCJHBGILNG;

	protected bool BDLCMMIJKEF;

	protected SteamAPIWarningMessageHook_t FCKENIIKHNN;

	protected static SteamManager DAACMOGJJHN
	{
		get
		{
			if (GBCJHBGILNG == null)
			{
				return new GameObject("SteamManager").AddComponent<SteamManager>();
			}
			return GBCJHBGILNG;
		}
	}

	public static bool LHAIOCMDOLP => DAACMOGJJHN.BDLCMMIJKEF;

	protected virtual void Awake()
	{
		if (GBCJHBGILNG != null)
		{
			UnityEngine.Object.Destroy(base.gameObject);
			return;
		}
		GBCJHBGILNG = this;
		if (GIPGBMFFCAH)
		{
			throw new Exception("Tried to Initialize the SteamAPI twice in one session!");
		}
		UnityEngine.Object.DontDestroyOnLoad(base.gameObject);
		if (!Packsize.Test())
		{
			Debug.LogError("[Steamworks.NET] Packsize Test returned false, the wrong version of Steamworks.NET is being run in this platform.", this);
		}
		if (!DllCheck.Test())
		{
			Debug.LogError("[Steamworks.NET] DllCheck Test returned false, One or more of the Steamworks binaries seems to be the wrong version.", this);
		}
		try
		{
			if (SteamAPI.RestartAppIfNecessary(AppId_t.Invalid))
			{
				Debug.Log("[Steamworks.NET] Shutting down because RestartAppIfNecessary returned true. Steam will restart the application.");
				Application.Quit();
				return;
			}
		}
		catch (DllNotFoundException ex)
		{
			Debug.LogError("[Steamworks.NET] Could not load [lib]steam_api.dll/so/dylib. It's likely not in the correct location. Refer to the README for more details.\n" + ex, this);
			Application.Quit();
			return;
		}
		BDLCMMIJKEF = SteamAPI.Init();
		if (!BDLCMMIJKEF)
		{
			Debug.LogError("[Steamworks.NET] SteamAPI_Init() failed. Refer to Valve's documentation or the comment above this line for more information.", this);
		}
		else
		{
			GIPGBMFFCAH = true;
		}
	}

	protected virtual void OnEnable()
	{
		if (GBCJHBGILNG == null)
		{
			GBCJHBGILNG = this;
		}
		if (BDLCMMIJKEF && FCKENIIKHNN == null)
		{
			FCKENIIKHNN = KLIAHBMLPIL;
			SteamClient.SetWarningMessageHook(FCKENIIKHNN);
		}
	}

	protected virtual void OnDestroy()
	{
		if (!(GBCJHBGILNG != this))
		{
			GBCJHBGILNG = null;
			if (BDLCMMIJKEF)
			{
				SteamAPI.Shutdown();
			}
		}
	}

	[MonoPInvokeCallback(typeof(SteamAPIWarningMessageHook_t))]
	protected static void KLIAHBMLPIL(int OLBLCFAPOBG, StringBuilder PBGDHMALLFB)
	{
		Debug.LogWarning(PBGDHMALLFB);
	}

	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void InitOnPlayMode()
	{
		GIPGBMFFCAH = false;
		GBCJHBGILNG = null;
	}

	protected virtual void Update()
	{
		if (BDLCMMIJKEF)
		{
			SteamAPI.RunCallbacks();
		}
	}
}
