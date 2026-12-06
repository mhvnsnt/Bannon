package
{
   import flash.system.Capabilities;
   import flash.ui.GameInputControl;
   import flash.ui.GameInputDevice;
   
   public final class GameInputControlName
   {
      
      public static const DPAD_UP:String = "dpadUp";
      
      public static const DPAD_DOWN:String = "dpadDown";
      
      public static const DPAD_LEFT:String = "dpadLeft";
      
      public static const DPAD_RIGHT:String = "dpadRight";
      
      public static const BUTTON_O:String = "buttonO";
      
      public static const BUTTON_A:String = "buttonA";
      
      public static const BUTTON_U:String = "buttonU";
      
      public static const BUTTON_Y:String = "buttonY";
      
      public static const TRIGGER_TOP_LEFT:String = "triggerTopLeft";
      
      public static const TRIGGER_TOP_RIGHT:String = "triggerTopRight";
      
      public static const TRIGGER_BOTTOM_LEFT:String = "triggerBottomLeft";
      
      public static const TRIGGER_BOTTOM_RIGHT:String = "triggerBottomRight";
      
      public static const JOYSTICK_LEFT:String = "joystickLeft";
      
      public static const JOYSTICK_RIGHT:String = "joystickRight";
      
      public static const JOYSTICK_LEFT_X:String = "joystickLeftX";
      
      public static const JOYSTICK_LEFT_Y:String = "joystickLeftY";
      
      public static const JOYSTICK_LEFT_TRIGGER:String = "joystickLeftTrigger";
      
      public static const JOYSTICK_RIGHT_X:String = "joystickRightX";
      
      public static const JOYSTICK_RIGHT_Y:String = "joystickRightY";
      
      public static const JOYSTICK_RIGHT_TRIGGER:String = "joystickRightTrigger";
      
      public static const JOYSTICK_GENERIC:String = "joystickGeneric";
      
      public static const DPAD_UP_DOWN:String = "dpadUpDown";
      
      public static const DPAD_LEFT_RIGHT:String = "dpadLeftRight";
      
      public static const BUTTON_START:String = "buttonStart";
      
      public static const BUTTON_B:String = "buttonB";
      
      public static const BUTTON_X:String = "buttonX";
      
      public static const UNKNOWN:String = "unknown";
      
      public static const STICK_LEFT_X:String = "stickLeftX";
      
      public static const STICK_LEFT_Y:String = "stickLeftY";
      
      public static const STICK_RIGHT_X:String = "stickRightX";
      
      public static const STICK_RIGHT_Y:String = "stickRightY";
      
      public static const STICK_LEFT_BUTTON:String = "stickLeftButton";
      
      public static const STICK_RIGHT_BUTTON:String = "stickRightButton";
      
      public static const LEFT_TRIGGER:String = "leftTrigger";
      
      public static const RIGHT_TRIGGER:String = "rightTrigger";
      
      public static const LEFT_SHOULDER:String = "leftShoulder";
      
      public static const RIGHT_SHOULDER:String = "rightShoulder";
      
      public static const BUTTON_BACK:String = "buttonBack";
      
      public static const BUTTON_HOME:String = "buttonHome";
      
      public function GameInputControlName()
      {
         super();
      }
      
      public static function initialize(device:GameInputDevice) : void
      {
         var control:GameInputControl = null;
         var index:int = 0;
         if(device.name == "OUYA Game Controller" && Capabilities.manufacturer.search("Android") >= 0)
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "joystickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "joystickLeftY";
                     break;
                  case "AXIS_17":
                     control.name = "joystickLeftTrigger";
                     break;
                  case "AXIS_11":
                     control.name = "joystickRightX";
                     break;
                  case "AXIS_14":
                     control.name = "joystickRightY";
                     break;
                  case "AXIS_18":
                     control.name = "joystickRightTrigger";
                     break;
                  case "AXIS_32":
                     control.name = "joystickGeneric";
                     break;
                  case "BUTTON_19":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_20":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_21":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_22":
                     control.name = "dpadRight";
                     break;
                  case "BUTTON_96":
                     control.name = "buttonO";
                     break;
                  case "BUTTON_97":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_99":
                     control.name = "buttonU";
                     break;
                  case "BUTTON_100":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_102":
                     control.name = "triggerTopLeft";
                     break;
                  case "BUTTON_103":
                     control.name = "triggerTopRight";
                     break;
                  case "BUTTON_104":
                     control.name = "triggerBottomLeft";
                     break;
                  case "BUTTON_105":
                     control.name = "triggerBottomRight";
                     break;
                  case "BUTTON_106":
                     control.name = "joystickLeft";
                     break;
                  case "BUTTON_107":
                     control.name = "joystickRight";
               }
               index++;
            }
         }
         else if(device.name == "Microsoft X-Box 360 pad" && Capabilities.manufacturer.search("Android") >= 0)
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "joystickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "joystickLeftY";
                     break;
                  case "AXIS_17":
                     control.name = "joystickLeftTrigger";
                     break;
                  case "AXIS_11":
                     control.name = "joystickRightX";
                     break;
                  case "AXIS_14":
                     control.name = "joystickRightY";
                     break;
                  case "AXIS_18":
                     control.name = "joystickRightTrigger";
                     break;
                  case "AXIS_15":
                     control.name = "dpadLeftRight";
                     break;
                  case "AXIS_16":
                     control.name = "dpadUpDown";
                     break;
                  case "BUTTON_96":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_97":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_99":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_100":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_102":
                     control.name = "triggerTopLeft";
                     break;
                  case "BUTTON_103":
                     control.name = "triggerTopRight";
                     break;
                  case "BUTTON_106":
                     control.name = "joystickLeft";
                     break;
                  case "BUTTON_107":
                     control.name = "joystickRight";
                     break;
                  case "BUTTON_108":
                     control.name = "buttonStart";
               }
               index++;
            }
         }
         else if(device.name == "Xbox 360 Controller (XInput STANDARD GAMEPAD)" && (Capabilities.manufacturer == "Adobe Windows" || Capabilities.manufacturer == "Google Pepper"))
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_2":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightY";
                     break;
                  case "BUTTON_4":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_5":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_6":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_7":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_8":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_9":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_10":
                     control.name = "leftTrigger";
                     break;
                  case "BUTTON_11":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_12":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_13":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_14":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_15":
                     control.name = "stickRightButton";
                     break;
                  case "BUTTON_16":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_17":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_18":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_19":
                     control.name = "dpadRight";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if(device.name == "Logitech Cordless RumblePad 2 USB" && Capabilities.manufacturer == "Adobe Windows")
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_2":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightY";
                     break;
                  case "BUTTON_4":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_5":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_6":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_7":
                     control.name = "dpadRight";
                     break;
                  case "BUTTON_8":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_9":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_10":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_11":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_12":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_13":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_14":
                     control.name = "leftTrigger";
                     break;
                  case "BUTTON_15":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_16":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_17":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_18":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_19":
                     control.name = "stickRightButton";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if((device.name == "Gamepad for Xbox 360" || device.name == "Wireless 360 Controller" || device.name == "Controller") && Capabilities.manufacturer == "Adobe Macintosh")
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_2":
                     control.name = "leftTrigger";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_4":
                     control.name = "stickRightY";
                     break;
                  case "AXIS_5":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_6":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_7":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_8":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_9":
                     control.name = "dpadRight";
                     break;
                  case "BUTTON_10":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_11":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_12":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_13":
                     control.name = "stickRightButton";
                     break;
                  case "BUTTON_14":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_15":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_16":
                     control.name = "buttonHome";
                     break;
                  case "BUTTON_17":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_18":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_19":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_20":
                     control.name = "buttonY";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if((device.name.search("Gamepad for Xbox 360") >= 0 || device.name.search("Wireless 360 Controller") >= 0 || device.name.search("Controller (STANDARD GAMEPAD") >= 0) && Capabilities.manufacturer == "Google Pepper")
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_2":
                     control.name = "leftTrigger";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_4":
                     control.name = "stickRightY";
                     break;
                  case "AXIS_5":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_6":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_7":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_8":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_9":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_10":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_11":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_12":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_13":
                     control.name = "stickRightButton";
                     break;
                  case "BUTTON_14":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_15":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_16":
                     control.name = "buttonHome";
                     break;
                  case "BUTTON_17":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_18":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_19":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_20":
                     control.name = "dpadRight";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if(device.name == "Logitech Cordless RumblePad 2" && Capabilities.manufacturer == "Adobe Macintosh")
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "unknown";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_2":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_4":
                     control.name = "stickRightY";
                     break;
                  case "BUTTON_5":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_6":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_7":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_8":
                     control.name = "dpadRight";
                     break;
                  case "BUTTON_9":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_10":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_11":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_12":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_13":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_14":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_15":
                     control.name = "leftTrigger";
                     break;
                  case "BUTTON_16":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_17":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_18":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_19":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_20":
                     control.name = "stickRightButton";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if(device.name.search("Logitech Cordless RumblePad 2") >= 0 && Capabilities.manufacturer == "Google Pepper")
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               switch(control.id)
               {
                  case "AXIS_0":
                     control.name = "stickLeftX";
                     break;
                  case "AXIS_1":
                     control.name = "stickLeftY";
                     break;
                  case "AXIS_2":
                     control.name = "stickRightX";
                     break;
                  case "AXIS_3":
                     control.name = "stickRightY";
                     break;
                  case "BUTTON_4":
                     control.name = "buttonA";
                     break;
                  case "BUTTON_5":
                     control.name = "buttonB";
                     break;
                  case "BUTTON_6":
                     control.name = "buttonX";
                     break;
                  case "BUTTON_7":
                     control.name = "buttonY";
                     break;
                  case "BUTTON_8":
                     control.name = "leftShoulder";
                     break;
                  case "BUTTON_9":
                     control.name = "rightShoulder";
                     break;
                  case "BUTTON_10":
                     control.name = "leftTrigger";
                     break;
                  case "BUTTON_11":
                     control.name = "rightTrigger";
                     break;
                  case "BUTTON_12":
                     control.name = "buttonBack";
                     break;
                  case "BUTTON_13":
                     control.name = "buttonStart";
                     break;
                  case "BUTTON_14":
                     control.name = "stickLeftButton";
                     break;
                  case "BUTTON_15":
                     control.name = "stickRightButton";
                     break;
                  case "BUTTON_16":
                     control.name = "dpadUp";
                     break;
                  case "BUTTON_17":
                     control.name = "dpadDown";
                     break;
                  case "BUTTON_18":
                     control.name = "dpadLeft";
                     break;
                  case "BUTTON_19":
                     control.name = "dpadRight";
                     break;
                  default:
                     control.name = "unknown";
               }
               index++;
            }
         }
         else if(Capabilities.manufacturer.search("iOS") >= 0)
         {
            for(index = 0; index < device.numControls; )
            {
               control = device.getControlAt(index);
               control.name = control.id;
               index++;
            }
         }
         else
         {
            index = 0;
            while(index < device.numControls)
            {
               control = device.getControlAt(index);
               control.name = "unknown";
               index++;
            }
         }
      }
   }
}

