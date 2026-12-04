// Copyright BANNON. Generated wrapper: compiles the S5 physics laws (native/include/bannon_*.h) as-is in one TU.
// <algorithm> is included first because bannon_rig.h (pulled in by several rule headers) calls std::min/std::max without including <algorithm>
// itself. Prepending it here leaves the headers untouched.
// One TU for all ten S5 headers (not ten one-line files): the laws cross-include each other (the state switch
// includes the ragdoll, condition, and KO laws; the kickout law includes the referee law), so a single TU is
// the honest compile check that the package holds together.
#include "CoreMinimal.h"
#include <algorithm>
THIRD_PARTY_INCLUDES_START
#include "bannon_body.h"
#include "bannon_condition.h"
#include "bannon_counter.h"
#include "bannon_kickout.h"
#include "bannon_botch.h"
#include "bannon_grab.h"
#include "bannon_ko.h"
#include "bannon_rope.h"
#include "bannon_safety.h"
#include "bannon_stateswitch.h"
THIRD_PARTY_INCLUDES_END
