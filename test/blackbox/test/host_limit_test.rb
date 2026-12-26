# frozen_string_literal: true

require 'helper'

class HostLimitTest < Minitest::Test
  include MasterHelpers

  def test_too_many_servers_on_one_host_removes_them_and_bans_the_host
    games = (0...20).map { |i| FakeServer.new(3001 + (i * 2)) }
    games.each { |g| g.heartbeat(LIMITS, statechanged: 1) }
    games.each { |g| refute_nil g.next_query }
    assert wait_until { games.all? { |g| servers_txt('limits').include?("#{SELF}:#{g.port - 1}") } }

    games << FakeServer.new(3041)
    games.last.heartbeat(LIMITS, statechanged: 1)
    assert wait_until { servers_txt('limits').none? { |s| s.start_with?("#{SELF}:") } }

    late = FakeServer.new(3043)
    late.heartbeat(LIMITS, statechanged: 1)
    assert_nil late.next_query(2)
  ensure
    games&.each(&:close)
    late&.close
  end
end
