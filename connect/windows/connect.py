import tkinter as tk
from tkinter import ttk
import socket, webbrowser
def pad(s):
    b=s.encode('utf-8')+b'\0'
    return b+b'\0'*((-len(b))%4)
root=tk.Tk()
root.title('Caeli Connect')
root.geometry('560x490')
root.configure(bg='#111322')
style=ttk.Style();style.theme_use('clam')
style.configure('TButton',background='#6953cd',foreground='white',padding=10)
style.configure('TLabel',background='#111322',foreground='white')
ttk.Label(root,text='CAELI CONNECT',font=('Segoe UI',24,'bold')).pack(pady=18)
host=tk.StringVar(value='127.0.0.1')
ttk.Label(root,text='VRChat device IP • UDP 9000').pack()
ttk.Entry(root,textvariable=host,width=40).pack(pady=8)
msg=tk.Text(root,height=5,width=48,bg='#22243a',fg='white',insertbackground='white');msg.pack(pady=8)
status=tk.StringVar(value='Enable OSC in VRChat before sending.')
def send(s):
    if len(s)>144:
        status.set('Maximum 144 characters');return
    try:
        with socket.socket(socket.AF_INET,socket.SOCK_DGRAM) as sock:
            sock.sendto(pad('/chatbox/input')+pad(',sTT')+pad(s),(host.get().strip(),9000))
        status.set('Sent via OSC (delivery not confirmed)')
    except Exception as e: status.set(str(e))
ttk.Button(root,text='Send message',command=lambda:send(msg.get('1.0','end-1c'))).pack(fill='x',padx=45,pady=3)
ttk.Button(root,text='AFK',command=lambda:send('Away for a moment')).pack(fill='x',padx=45,pady=3)
active=False
index=0
def tick():
    global index
    if not active:return
    lines=msg.get('1.0','end-1c').splitlines() or ['']
    send(lines[index%len(lines)]);index+=1;root.after(5000,tick)
def toggle():
    global active
    active=not active
    if active:tick()
    status.set('Rotation '+('enabled' if active else 'disabled'))
ttk.Button(root,text='Toggle rotating messages',command=toggle).pack(fill='x',padx=45,pady=3)
ttk.Button(root,text='VRChat account website',command=lambda:webbrowser.open('https://vrchat.com/home')).pack(fill='x',padx=45,pady=3)
ttk.Label(root,textvariable=status,wraplength=460).pack(pady=12)
root.mainloop()
