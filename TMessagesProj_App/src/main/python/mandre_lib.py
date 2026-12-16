"""Совместимость с популярной библиотекой mandre_lib для плагинов exteraGram."""
import json
import os
import traceback

from java import jclass
import android_utils
import client_utils
from ui import alert as _alert, bulletin as _bulletin


_App = jclass("org.telegram.messenger.ApplicationLoader")


def _prefs(name="mandre_lib_prefs"):
    return _App.applicationContext.getSharedPreferences(str(name), 0)


class MandreUI:
    @staticmethod
    def show_toast(text, *args):
        _bulletin.BulletinHelper.show_info(str(text))

    @staticmethod
    def show_info(text, *args):
        _bulletin.BulletinHelper.show_info(str(text))

    @staticmethod
    def show_error(text, *args):
        _bulletin.BulletinHelper.show_error(str(text))

    @staticmethod
    def show_dialog(title, message, positive="OK", on_positive=None, negative=None, on_negative=None):
        def _run():
            b = _alert.AlertDialogBuilder(_alert.AlertDialogBuilder.get_activity() if hasattr(_alert.AlertDialogBuilder, "get_activity") else client_utils.get_last_fragment().getParentActivity())
            b.set_title(str(title))
            b.set_message(str(message))
            if positive:
                b.set_positive_button(str(positive), on_positive)
            if negative:
                b.set_negative_button(str(negative), on_negative)
            b.show()
        android_utils.run_on_ui_thread(_run)


class MandreData:
    @staticmethod
    def _key(plugin_id, key):
        return f"{plugin_id}:{key}" if plugin_id else str(key)

    @staticmethod
    def get(plugin_id, key, default=None):
        raw = _prefs().getString(MandreData._key(plugin_id, key), None)
        if raw is None:
            return default
        try:
            return json.loads(raw)
        except Exception:
            return raw

    @staticmethod
    def set(plugin_id, key, value):
        try:
            raw = json.dumps(value)
        except Exception:
            raw = str(value)
        _prefs().edit().putString(MandreData._key(plugin_id, key), raw).apply()

    @staticmethod
    def delete(plugin_id, key):
        _prefs().edit().remove(MandreData._key(plugin_id, key)).apply()


class MandreMessages:
    @staticmethod
    def send(peer_id, text, reply_to=None):
        return client_utils.send_message({"peer": peer_id, "message": str(text), "replyToMsg": reply_to})


class MandreChats:
    @staticmethod
    def open(username_or_id):
        try:
            frag = client_utils.get_last_fragment()
            mc = client_utils.get_messages_controller()
            if isinstance(username_or_id, str):
                mc.openByUserName(username_or_id.lstrip("@"), frag, 0)
            else:
                frag.presentFragment(jclass("org.telegram.ui.ChatActivity")(None))
        except Exception:
            android_utils.log(traceback.format_exc())


class MandreSettings:
    get = staticmethod(MandreData.get)
    set = staticmethod(MandreData.set)


class Mandre:
    UI = MandreUI
    Data = MandreData
    Messages = MandreMessages
    Chats = MandreChats
    Settings = MandreSettings

    @staticmethod
    def register(plugin=None, *args, **kwargs):
        return True

    @staticmethod
    def use_persistent_storage(*args, **kwargs):
        return MandreData

    def __getattr__(self, name):
        def _noop(*args, **kwargs):
            return None
        return _noop


MandreLib = Mandre
log = android_utils.log
show_toast = MandreUI.show_toast
show_error = MandreUI.show_error


def __getattr__(name):
    def _fallback(*args, **kwargs):
        return None
    return _fallback
