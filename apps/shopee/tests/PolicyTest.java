package app.nity.companion;
import java.time.*;
public final class PolicyTest {
 static int checks;
 static void check(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
 public static void main(String[] args){
  check(InAppPolicy.needsAttention("Verification\nRefresh"));
  check(InAppPolicy.needsAttention("Please slide to complete the puzzle"));
  check(InAppPolicy.needsAttention("ENTER OTP"));
  check(InAppPolicy.needsAttention("Log in to Shopee"));
  check(!InAppPolicy.needsAttention("Coins Reward Page\nCheck-in daily to earn :\nToday\nEarn Shopee Coins"));
  check(!InAppPolicy.needsAttention("Harvest Now\n5 Coins"));
  long before=ZonedDateTime.of(2026,12,8,8,59,59,0,ZoneId.of("Asia/Kuala_Lumpur")).toInstant().toEpochMilli();
  long due=before+1000;
  check(!DailyPolicy.due(before,""));check(DailyPolicy.due(due,""));check(!DailyPolicy.due(due,DailyPolicy.day(due)));
  check(DailyPolicy.due(due+86400000L,DailyPolicy.day(due)));
  System.out.println(checks+" verification and Malaysia daily-boundary checks passed");
 }
}
